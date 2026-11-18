package vn.edu.ptit.garage;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import vn.edu.ptit.garage.appointment.*;
import vn.edu.ptit.garage.auth.*;
import vn.edu.ptit.garage.common.ApiException;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("demo")
class BookingIntegrationTest {
    @Test void availabilityRespectsTheLeadTimeOfTheAuthenticatedRole() throws Exception {
        when(clock.instant()).thenReturn(Instant.parse("2026-11-18T01:00:00Z"));
        mvc.perform(get("/api/v1/availability").param("date","2026-11-18").param("serviceIds","1")
                .with(user(new GaragePrincipal(reception,""))))
            .andExpect(status().isOk()).andExpect(jsonPath("$[0].startAt").value("2026-11-18T01:00:00Z"));
        mvc.perform(get("/api/v1/availability").param("date","2026-11-18").param("serviceIds","1")
                .with(user(new GaragePrincipal(customer,""))))
            .andExpect(status().isOk()).andExpect(jsonPath("$[0].startAt").value("2026-11-18T03:00:00Z"));
    }
    @Autowired AppointmentService service;
    @Autowired AuthRepository users;
    @Autowired JdbcTemplate jdbc;
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @MockitoBean Clock clock;
    User customer,other,reception,tech;
    long vehicle,otherVehicle;
    final Instant start=Instant.parse("2026-11-20T02:00:00Z");
    @BeforeEach void reset() {
        String database = jdbc.execute((org.springframework.jdbc.core.ConnectionCallback<String>) c -> c.getMetaData().getURL());
        if (!database.startsWith("jdbc:h2:mem:") && !(this instanceof PostgresBookingIntegrationTest && database.startsWith(PostgresBookingIntegrationTest.DATABASE.getJdbcUrl()))) {
            throw new IllegalStateException("Booking tests require an isolated in-memory or test container database");
        }
        when(clock.instant()).thenReturn(Instant.parse("2026-11-18T00:00:00Z"));
        for(String table:List.of("idempotency_record","appointment_history","technician_slot","bay_slot","appointment_service","appointment")) jdbc.update("DELETE FROM "+table);
        jdbc.update("UPDATE bay SET active=TRUE");
        jdbc.update("UPDATE service_item SET active=TRUE");
        jdbc.update("UPDATE service_item SET price=150000 WHERE id=1");
        customer=users.credential("customer@garage.test").orElseThrow().user();other=users.credential("customer2@garage.test").orElseThrow().user();
        reception=users.credential("reception@garage.test").orElseThrow().user();tech=users.credential("tech@garage.test").orElseThrow().user();
        vehicle=jdbc.queryForObject("SELECT id FROM vehicle WHERE customer_id=? ORDER BY id LIMIT 1",Long.class,customer.id());
        otherVehicle=jdbc.queryForObject("SELECT id FROM vehicle WHERE customer_id=? ORDER BY id LIMIT 1",Long.class,other.id());
    }
    AppointmentInput.Create input(long id,Instant time,List<Long> ids) { return new AppointmentInput.Create(id,ids,time,"Kiểm tra xe"); }
    Appointment book(User user,long id,Instant time) { return service.create(user,user.id(),input(id,time,List.of(1L)),UUID.randomUUID().toString()).appointment(); }
    @Test void booksContiguousSlotsWithServerPrice() {
        var a=service.create(customer,customer.id(),input(vehicle,start,List.of(1L,2L)),UUID.randomUUID().toString()).appointment();
        assertThat(a.estimatedTotal()).isEqualByComparingTo("550000");
        assertThat(a.endAt()).isEqualTo(start.plusSeconds(3600));
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM bay_slot WHERE appointment_id=?",Integer.class,a.id())).isEqualTo(2);
    }
    @Test void duplicateKeyReturnsSameAppointmentAndChangedPayloadConflicts() {
        String key=UUID.randomUUID().toString();var a=service.create(customer,customer.id(),input(vehicle,start,List.of(1L)),key);
        var replay=service.create(customer,customer.id(),input(vehicle,start,List.of(1L)),key);
        assertThat(replay.replayed()).isTrue();assertThat(replay.appointment().id()).isEqualTo(a.appointment().id());
        assertThatThrownBy(()->service.create(customer,customer.id(),input(vehicle,start.plusSeconds(1800),List.of(1L)),key)).isInstanceOf(ApiException.class).hasMessageContaining("Khóa yêu cầu");
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM appointment",Integer.class)).isEqualTo(1);
    }
    @Test void vehicleCannotBeBookedInTwoBaysAtOnce() {
        book(customer,vehicle,start);
        assertThatThrownBy(()->book(customer,vehicle,start)).isInstanceOf(ApiException.class).hasMessageContaining("Xe đã có lịch");
    }
    @Test void failedReschedulePreservesOriginalBookingAndSlots() {
        jdbc.update("UPDATE bay SET active=FALSE WHERE id<>1");
        var a=book(customer,vehicle,start);book(other,otherVehicle,start.plusSeconds(3600));
        assertThatThrownBy(()->service.reschedule(customer,a.id(),new AppointmentInput.Reschedule(start.plusSeconds(3600),0,""))).isInstanceOf(ApiException.class);
        var unchanged=service.read(customer,a.id());assertThat(unchanged.startAt()).isEqualTo(start);assertThat(unchanged.version()).isZero();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM bay_slot WHERE appointment_id=?",Integer.class,a.id())).isEqualTo(1);
    }
    @Test void cancellationReleasesSlotAndCannotBeRepeatedWithStaleVersion() {
        var a=book(customer,vehicle,start);var cancelled=service.cancel(customer,a.id(),new AppointmentInput.Cancel(0,"Đổi kế hoạch"));
        assertThat(cancelled.status()).isEqualTo("CANCELLED");assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM bay_slot WHERE appointment_id=?",Integer.class,a.id())).isZero();
        assertThatThrownBy(()->service.cancel(customer,a.id(),new AppointmentInput.Cancel(0,"Lặp"))).isInstanceOf(ApiException.class).hasMessageContaining("vừa được cập nhật");
    }
    @Test void cutoffAllowsExactBoundaryAndRejectsOneSecondLate() {
        var a=book(customer,vehicle,start);when(clock.instant()).thenReturn(start.minusSeconds(7199));
        assertThatThrownBy(()->service.cancel(customer,a.id(),new AppointmentInput.Cancel(0,"Lý do"))).isInstanceOf(ApiException.class);
        when(clock.instant()).thenReturn(start.minusSeconds(7200));
        assertThat(service.cancel(customer,a.id(),new AppointmentInput.Cancel(0,"Lý do")).status()).isEqualTo("CANCELLED");
    }
    @Test void priceChangesDoNotRewriteExistingAppointment() {
        var a=book(customer,vehicle,start);jdbc.update("UPDATE service_item SET price=900000 WHERE id=1");
        assertThat(service.detail(customer,a.id()).services().getFirst().price()).isEqualByComparingTo("150000");
    }
    @Test void rejectsLunchBreakDuplicateServicesAndInactiveServices() {
        assertThatThrownBy(()->service.create(customer,customer.id(),input(vehicle,Instant.parse("2026-11-20T04:30:00Z"),List.of(1L,2L)),UUID.randomUUID().toString())).isInstanceOf(ApiException.class);
        assertThatThrownBy(()->service.create(customer,customer.id(),input(vehicle,start,List.of(1L,1L)),UUID.randomUUID().toString())).isInstanceOf(ApiException.class);
        jdbc.update("UPDATE service_item SET active=FALSE WHERE id=1");
        assertThatThrownBy(()->book(customer,vehicle,start)).isInstanceOf(ApiException.class);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM appointment",Integer.class)).isZero();
    }
    @Test void rejectsOtherCustomersVehicleAndAppointment() throws Exception {
        var a=book(other,otherVehicle,start);
        assertThatThrownBy(()->book(customer,otherVehicle,start)).isInstanceOf(ApiException.class);
        mvc.perform(get("/api/v1/appointments/"+a.id()).with(user(new GaragePrincipal(customer,"")))).andExpect(status().isNotFound());
        mvc.perform(patch("/api/v1/vehicles/"+otherVehicle).with(user(new GaragePrincipal(customer,""))).with(csrf()).contentType("application/json").content(json.writeValueAsString(Map.of("plate","30B11111","brand","Toyota","model","Vios","manufactureYear",2023)))).andExpect(status().isNotFound());
    }
    @Test void concurrentRequestsCompeteForLastBayUsingSeparateTransactions() throws Exception {
        jdbc.update("UPDATE bay SET active=FALSE WHERE id<>1");var gate=new CountDownLatch(1);
        try(var executor=Executors.newFixedThreadPool(2)) {
            var one=executor.submit(()->attempt(gate,customer,vehicle));var two=executor.submit(()->attempt(gate,other,otherVehicle));gate.countDown();
            assertThat(List.of(one.get(),two.get())).containsExactlyInAnyOrder(true,false);
        }
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM appointment",Integer.class)).isEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM bay_slot",Integer.class)).isEqualTo(1);
    }
    boolean attempt(CountDownLatch gate,User user,long id) throws Exception { gate.await();try { book(user,id,start);return true; } catch(ApiException ex) { if(ex.status()!=409) throw ex;return false; } }
    @Test void technicianCannotBeDoubleAssignedAndOnlyAssignedTechnicianCanStart() {
        var a=book(customer,vehicle,start);var b=book(other,otherVehicle,start);
        service.transition(reception,a.id(),new AppointmentInput.Transition("CONFIRMED",0,""));service.transition(reception,b.id(),new AppointmentInput.Transition("CONFIRMED",0,""));
        service.assign(reception,a.id(),new AppointmentInput.Assignment(tech.id(),1));
        assertThatThrownBy(()->service.assign(reception,b.id(),new AppointmentInput.Assignment(tech.id(),1))).isInstanceOf(ApiException.class).hasMessageContaining("Kỹ thuật viên đã có");
        service.transition(reception,a.id(),new AppointmentInput.Transition("CHECKED_IN",2,""));when(clock.instant()).thenReturn(start);
        assertThatThrownBy(()->service.transition(reception,a.id(),new AppointmentInput.Transition("IN_PROGRESS",3,""))).isInstanceOf(ApiException.class);
        assertThat(service.transition(tech,a.id(),new AppointmentInput.Transition("IN_PROGRESS",3,"")).status()).isEqualTo("IN_PROGRESS");
    }
    @Test void rescheduleClearsAssignmentAndReturnsPending() {
        var a=book(customer,vehicle,start);service.transition(reception,a.id(),new AppointmentInput.Transition("CONFIRMED",0,""));service.assign(reception,a.id(),new AppointmentInput.Assignment(tech.id(),1));
        var moved=service.reschedule(customer,a.id(),new AppointmentInput.Reschedule(start.plusSeconds(3600),2,""));
        assertThat(moved.status()).isEqualTo("PENDING");assertThat(moved.technicianId()).isNull();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM technician_slot WHERE appointment_id=?",Integer.class,a.id())).isZero();
    }
    @Test void sessionLoginRequiresCsrfAndCustomerCannotUseAdminEndpoints() throws Exception {
        String payload=json.writeValueAsString(Map.of("email","customer@garage.test","password","Demo@12345"));
        mvc.perform(post("/api/v1/auth/login").contentType("application/json").content(payload)).andExpect(status().isForbidden());
        var login=mvc.perform(post("/api/v1/auth/login").with(csrf()).contentType("application/json").content(payload)).andExpect(status().isOk()).andReturn();
        var session=(org.springframework.mock.web.MockHttpSession)login.getRequest().getSession(false);
        mvc.perform(get("/api/v1/auth/me").session(session)).andExpect(status().isOk()).andExpect(jsonPath("$.role").value("CUSTOMER"));
        mvc.perform(get("/api/v1/admin/users").session(session)).andExpect(status().isForbidden());
    }
    @Test void registrationCannotSetRoleAndUnknownInputIsRejected() throws Exception {
        mvc.perform(post("/api/v1/auth/register").with(csrf()).contentType("application/json").content("{\"fullName\":\"Test\",\"email\":\"test@garage.test\",\"phone\":\"0900000000\",\"password\":\"Password12345\",\"role\":\"ADMIN\"}"))
            .andExpect(status().isBadRequest());
    }
}
