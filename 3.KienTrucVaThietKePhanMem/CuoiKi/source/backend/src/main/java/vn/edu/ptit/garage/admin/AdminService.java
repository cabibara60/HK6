package vn.edu.ptit.garage.admin;

import java.sql.Timestamp;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.ptit.garage.appointment.AppointmentRepository;
import vn.edu.ptit.garage.appointment.AppointmentService;
import vn.edu.ptit.garage.auth.AuthRepository;
import vn.edu.ptit.garage.auth.User;
import vn.edu.ptit.garage.catalog.CatalogController;
import vn.edu.ptit.garage.catalog.CatalogRepository;
import vn.edu.ptit.garage.catalog.ServiceItem;
import vn.edu.ptit.garage.common.ApiException;

@Service
public class AdminService {
    private final AppointmentRepository appointments;
    private final CatalogRepository catalog;
    private final AuthRepository users;
    private final JdbcTemplate jdbc;
    private final Clock clock;
    public AdminService(AppointmentRepository appointments,CatalogRepository catalog,AuthRepository users,JdbcTemplate jdbc,Clock clock) {
        this.appointments=appointments;this.catalog=catalog;this.users=users;this.jdbc=jdbc;this.clock=clock;
    }
    @Transactional public ServiceItem saveService(Long id,CatalogController.ServiceInput input) { appointments.lockSchedule();return catalog.save(id,input); }
    @Transactional public void saveBay(long id,CatalogController.BayInput input) {
        appointments.lockSchedule();
        if(!input.active() && jdbc.queryForObject("SELECT COUNT(*) FROM bay_slot WHERE bay_id=? AND start_at>=?",Integer.class,id,Timestamp.from(clock.instant().minusSeconds(1800)))>0)
            throw ApiException.conflict("BAY_IN_USE","Khoang đang có lịch. Hãy điều phối các lịch trước khi đóng khoang.");
        catalog.updateBay(id,input.name(),input.active());
    }
    @Transactional public User updateUser(User actor,long id,String role,boolean active) {
        if(!Set.of("CUSTOMER","RECEPTIONIST","TECHNICIAN","ADMIN").contains(role)) throw ApiException.rule("INVALID_ROLE","Vai trò không hợp lệ.");
        appointments.lockSchedule();var current=users.find(id).orElseThrow(ApiException::notFound);
        if(actor.id()==id && (!active || !role.equals("ADMIN"))) throw ApiException.rule("SELF_CHANGE","Không thể tự vô hiệu hóa hoặc hạ quyền của mình.");
        if(!active || !current.role().equals(role)) {
            int count=jdbc.queryForObject("SELECT COUNT(*) FROM appointment WHERE (customer_id=? OR technician_id=?) AND status NOT IN ('CANCELLED','REJECTED','COMPLETED','NO_SHOW')",Integer.class,id,id);
            if(count>0) throw ApiException.conflict("USER_IN_USE","Tài khoản còn lịch đang xử lý. Hãy điều phối trước khi đổi quyền hoặc vô hiệu hóa.");
        }
        users.update(id,role,active);return users.find(id).orElseThrow();
    }
    public List<Map<String,Object>> summary(LocalDate from,LocalDate to) {
        if(to.isBefore(from) || to.isAfter(from.plusDays(365))) throw ApiException.rule("INVALID_RANGE","Khoảng thống kê tối đa 365 ngày.");
        return jdbc.queryForList("SELECT status,COUNT(*) AS total,COALESCE(SUM(estimated_total),0) AS estimated_amount FROM appointment WHERE start_at>=? AND start_at<? GROUP BY status ORDER BY status",Timestamp.from(from.atStartOfDay(AppointmentService.ZONE).toInstant()),Timestamp.from(to.plusDays(1).atStartOfDay(AppointmentService.ZONE).toInstant()));
    }
}
