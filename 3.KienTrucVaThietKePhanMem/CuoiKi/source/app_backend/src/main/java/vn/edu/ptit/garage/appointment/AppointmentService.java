package vn.edu.ptit.garage.appointment;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.ptit.garage.auth.AuthRepository;
import vn.edu.ptit.garage.auth.User;
import vn.edu.ptit.garage.catalog.CatalogRepository;
import vn.edu.ptit.garage.catalog.ServiceItem;
import vn.edu.ptit.garage.common.ApiException;
import vn.edu.ptit.garage.vehicle.VehicleRepository;

@Service
public class AppointmentService {
    public static final ZoneId ZONE=ZoneId.of("Asia/Ho_Chi_Minh");
    private static final Set<String> CHANGEABLE=Set.of("PENDING","CONFIRMED");
    private static final Set<String> TERMINAL=Set.of("CANCELLED","REJECTED","NO_SHOW","COMPLETED");
    private static final Map<String,Set<String>> NEXT=Map.of(
        "PENDING",Set.of("CONFIRMED","REJECTED"),"CONFIRMED",Set.of("CHECKED_IN","NO_SHOW"),
        "CHECKED_IN",Set.of("IN_PROGRESS"),"IN_PROGRESS",Set.of("READY"),"READY",Set.of("COMPLETED"));
    private final AppointmentRepository appointments;
    private final CatalogRepository catalog;
    private final VehicleRepository vehicles;
    private final AuthRepository users;
    private final Clock clock;
    public AppointmentService(AppointmentRepository appointments,CatalogRepository catalog,VehicleRepository vehicles,AuthRepository users,Clock clock) {
        this.appointments=appointments;this.catalog=catalog;this.vehicles=vehicles;this.users=users;this.clock=clock;
    }
    public record Created(Appointment appointment,boolean replayed) {}
    @Transactional
    public Created create(User actor,long owner,AppointmentInput.Create input,String key) {
        if(!actor.staff() && (owner!=actor.id() || !actor.role().equals("CUSTOMER"))) throw ApiException.forbidden();
        if(key==null || !key.matches("[A-Za-z0-9_-]{16,64}")) throw new ApiException(400,"INVALID_IDEMPOTENCY_KEY","Yêu cầu cần Idempotency-Key dài 16–64 ký tự.");
        String note=Objects.requireNonNullElse(input.note(),"").trim();
        String payload=owner+"|"+input.vehicleId()+"|"+input.serviceIds().stream().sorted().toList()+"|"+input.startAt()+"|"+note;
        String hash=hash(payload);
        appointments.lockSchedule();
        var replay=appointments.replay(actor.id(),key);
        if(replay.isPresent()) {
            if(!replay.get().payloadHash().equals(hash)) throw ApiException.conflict("IDEMPOTENCY_CONFLICT","Khóa yêu cầu đã được dùng với dữ liệu khác.");
            return new Created(read(actor,replay.get().appointmentId()),true);
        }
        var customer=users.find(owner).orElseThrow(ApiException::notFound);
        if(!customer.active() || !customer.role().equals("CUSTOMER")) throw ApiException.rule("INVALID_CUSTOMER","Khách hàng không hoạt động.");
        var vehicle=vehicles.owned(input.vehicleId(),owner);
        if(!vehicle.active()) throw ApiException.rule("INVALID_VEHICLE","Xe đã ngừng sử dụng.");
        var services=catalog.selected(input.serviceIds());
        int duration=services.stream().mapToInt(ServiceItem::durationMinutes).sum();
        Instant end=validateNewTime(input.startAt(),duration,actor.staff());
        if(!appointments.vehicleFree(vehicle.id(),input.startAt(),end,0)) throw ApiException.conflict("VEHICLE_UNAVAILABLE","Xe đã có lịch trong khoảng thời gian này.");
        long bay=appointments.chooseBay(input.startAt(),end,0);
        String code="LH-"+UUID.randomUUID().toString().substring(0,8).toUpperCase(Locale.ROOT);
        long id=appointments.insert(code,owner,vehicle.id(),bay,input.startAt(),end,services,note,actor.id());
        appointments.reserve(id,bay,vehicle.id(),input.startAt(),end);
        appointments.event(id,actor.id(),"CREATED",null,"PENDING","Tạo lịch hẹn");
        appointments.remember(actor.id(),key,hash,id);
        return new Created(appointments.find(id),false);
    }
    public Appointment read(User actor,long id) {
        var a=appointments.find(id);
        if(actor.role().equals("CUSTOMER") && a.customerId()!=actor.id()) throw ApiException.notFound();
        if(actor.role().equals("TECHNICIAN") && !Objects.equals(a.technicianId(),actor.id())) throw ApiException.forbidden();
        return a;
    }
    public Appointment.Detail detail(User actor,long id) {
        var a=read(actor,id);
        return new Appointment.Detail(a,appointments.items(id),appointments.history(id,actor.role().equals("CUSTOMER")));
    }
    public Appointment.Page list(User actor,LocalDate date,String status,int page,int size) {
        Instant start=date==null?null:date.atStartOfDay(ZONE).toInstant();
        Instant end=date==null?null:date.plusDays(1).atStartOfDay(ZONE).toInstant();
        return appointments.list(actor,start,end,status,page,size);
    }
    public List<Appointment.Available> availability(User actor,LocalDate date,List<Long> serviceIds) {
        int duration=catalog.selected(serviceIds).stream().mapToInt(ServiceItem::durationMinutes).sum();
        LocalDate today=clock.instant().atZone(ZONE).toLocalDate();
        if(date.isBefore(today) || date.isAfter(today.plusDays(30)) || duration>240) return List.of();
        var occupied=new HashMap<Long,Set<Instant>>();
        appointments.occupied(date.atStartOfDay(ZONE).toInstant(),date.plusDays(1).atStartOfDay(ZONE).toInstant())
            .forEach(s->occupied.computeIfAbsent(s.bayId(),x->new HashSet<>()).add(s.startAt()));
        var bays=catalog.bays(false);var result=new ArrayList<Appointment.Available>();
        for(int minute=8*60;minute<17*60;minute+=30) {
            if(!openingWindow(minute,duration)) continue;
            Instant start=date.atStartOfDay(ZONE).plusMinutes(minute).toInstant();
            if(start.isBefore(clock.instant().plusSeconds(actor.staff()?0:7200))) continue;
            Instant end=start.plusSeconds(duration*60L);
            boolean free=bays.stream().anyMatch(b->{
                var taken=occupied.getOrDefault(b.id(),Set.of());
                for(Instant at=start;at.isBefore(end);at=at.plusSeconds(1800)) if(taken.contains(at)) return false;
                return true;
            });
            if(free) result.add(new Appointment.Available(start,end));
        }
        return result;
    }
    @Transactional
    public Appointment reschedule(User actor,long id,AppointmentInput.Reschedule input) {
        appointments.lockSchedule();var a=read(actor,id);version(a,input.expectedVersion());changeable(a);
        if(actor.staff()) requireReason(input.reason()); else cutoff(a);
        int duration=appointments.items(id).stream().mapToInt(Appointment.Item::durationMinutes).sum();
        Instant end=validateNewTime(input.startAt(),duration,actor.staff());
        if(!appointments.vehicleFree(a.vehicleId(),input.startAt(),end,id)) throw ApiException.conflict("VEHICLE_UNAVAILABLE","Xe đã có lịch khác trong khoảng thời gian này.");
        long bay=appointments.chooseBay(input.startAt(),end,id);
        appointments.release(id);appointments.reserve(id,bay,a.vehicleId(),input.startAt(),end);
        appointments.move(id,bay,input.startAt(),end);
        appointments.event(id,actor.id(),"RESCHEDULED",a.status(),"PENDING",a.startAt()+" -> "+input.startAt()+"; "+Objects.requireNonNullElse(input.reason(),"Khách đổi lịch"));
        return appointments.find(id);
    }
    @Transactional
    public Appointment cancel(User actor,long id,AppointmentInput.Cancel input) {
        appointments.lockSchedule();var a=read(actor,id);version(a,input.expectedVersion());changeable(a);
        if(!actor.staff()) cutoff(a);requireReason(input.reason());
        appointments.release(id);appointments.status(id,"CANCELLED",a.repairNote());
        appointments.event(id,actor.id(),"CANCELLED",a.status(),"CANCELLED",input.reason());return appointments.find(id);
    }
    @Transactional
    public Appointment assign(User actor,long id,AppointmentInput.Assignment input) {
        if(!actor.staff()) throw ApiException.forbidden();
        appointments.lockSchedule();var a=read(actor,id);version(a,input.expectedVersion());
        if(!Set.of("CONFIRMED","CHECKED_IN").contains(a.status())) throw ApiException.rule("INVALID_TRANSITION","Chỉ phân công lịch đã xác nhận hoặc đã tiếp nhận.");
        var technician=users.find(input.technicianId()).orElseThrow(ApiException::notFound);
        if(!technician.active() || !technician.role().equals("TECHNICIAN")) throw ApiException.rule("INVALID_TECHNICIAN","Kỹ thuật viên không hoạt động.");
        if(!appointments.technicianFree(technician.id(),a.startAt(),a.endAt(),id)) throw ApiException.conflict("TECHNICIAN_UNAVAILABLE","Kỹ thuật viên đã có công việc trong khoảng giờ này.");
        appointments.assign(id,technician.id());appointments.reserveTechnician(id,technician.id(),a.startAt(),a.endAt());
        appointments.event(id,actor.id(),"ASSIGNED",a.status(),a.status(),"Phân công: "+technician.fullName());return appointments.find(id);
    }
    @Transactional
    public Appointment transition(User actor,long id,AppointmentInput.Transition input) {
        appointments.lockSchedule();var a=read(actor,id);version(a,input.expectedVersion());
        String next=input.status();
        if(!NEXT.getOrDefault(a.status(),Set.of()).contains(next)) throw ApiException.rule("INVALID_TRANSITION","Không thể chuyển từ trạng thái hiện tại.");
        if(Set.of("IN_PROGRESS","READY").contains(next)) {
            if(!actor.role().equals("TECHNICIAN") || !Objects.equals(a.technicianId(),actor.id())) throw ApiException.forbidden();
        } else if(!actor.staff()) throw ApiException.forbidden();
        if(next.equals("IN_PROGRESS") && (clock.instant().isBefore(a.startAt()) || !clock.instant().isBefore(a.endAt())))
            throw ApiException.rule("OUTSIDE_RESERVED_TIME","Chỉ bắt đầu sửa trong khoảng thời gian đã được giữ chỗ.");
        if(next.equals("NO_SHOW") && clock.instant().isBefore(a.startAt().plusSeconds(1800))) throw ApiException.rule("TOO_EARLY","Chỉ đánh dấu vắng mặt sau giờ hẹn 30 phút.");
        if(Set.of("REJECTED","READY").contains(next)) requireReason(input.note());
        String repair=next.equals("READY")?input.note():a.repairNote();
        appointments.status(id,next,repair);
        if(TERMINAL.contains(next)) appointments.releaseFuture(id,clock.instant());
        appointments.event(id,actor.id(),"STATUS_CHANGED",a.status(),next,Objects.requireNonNullElse(input.note(),""));
        return appointments.find(id);
    }
    @Transactional
    public Appointment extend(User actor,long id,AppointmentInput.Extension input) {
        if(!actor.staff()) throw ApiException.forbidden();
        appointments.lockSchedule();var a=read(actor,id);version(a,input.expectedVersion());
        if(!Set.of("CONFIRMED","CHECKED_IN","IN_PROGRESS","READY").contains(a.status())) throw ApiException.rule("INVALID_TRANSITION","Lịch này không thể gia hạn.");
        long minutes=Duration.between(a.startAt(),input.endAt()).toMinutes();
        if(minutes>240 || !input.endAt().isAfter(a.endAt()) || !input.endAt().isAfter(clock.instant()) || !validWindow(a.startAt(),(int)minutes) || input.endAt().getEpochSecond()%1800!=0 || input.endAt().getNano()!=0)
            throw ApiException.rule("INVALID_TIME","Giờ gia hạn phải cùng buổi làm việc, theo ô 30 phút và sau giờ kết thúc cũ.");
        if(!appointments.bayFree(a.bayId(),a.endAt(),input.endAt(),id) || !appointments.vehicleFree(a.vehicleId(),a.endAt(),input.endAt(),id)) throw ApiException.conflict("SLOT_UNAVAILABLE","Không đủ chỗ để gia hạn.");
        if(a.technicianId()!=null && !appointments.technicianFree(a.technicianId(),a.endAt(),input.endAt(),id)) throw ApiException.conflict("TECHNICIAN_UNAVAILABLE","Kỹ thuật viên có lịch khác.");
        appointments.reserve(id,a.bayId(),a.vehicleId(),a.endAt(),input.endAt());
        if(a.technicianId()!=null) appointments.reserveTechnician(id,a.technicianId(),a.endAt(),input.endAt());
        appointments.extend(id,input.endAt());appointments.event(id,actor.id(),"EXTENDED",a.status(),a.status(),a.endAt()+" -> "+input.endAt()+"; "+input.reason());
        return appointments.find(id);
    }
    private Instant validateNewTime(Instant start,int duration,boolean staff) {
        var date=start.atZone(ZONE).toLocalDate();var today=clock.instant().atZone(ZONE).toLocalDate();
        if(!validWindow(start,duration) || date.isAfter(today.plusDays(30)) || start.isBefore(clock.instant().plusSeconds(staff?0:7200)))
            throw ApiException.rule("INVALID_TIME","Chọn ô 30 phút trong 08–12h hoặc 13–17h, trong 30 ngày tới; khách đặt trước ít nhất hai giờ.");
        return start.plusSeconds(duration*60L);
    }
    private static boolean validWindow(Instant start,int duration) {
        var local=start.atZone(ZONE);int minute=local.getHour()*60+local.getMinute();
        return duration>0 && duration<=240 && duration%30==0 && local.getSecond()==0 && local.getNano()==0 && minute%30==0 && openingWindow(minute,duration);
    }
    private static boolean openingWindow(int minute,int duration) { return (minute>=480 && minute+duration<=720) || (minute>=780 && minute+duration<=1020); }
    private void cutoff(Appointment a) { if(clock.instant().isAfter(a.startAt().minusSeconds(7200))) throw ApiException.rule("CANCELLATION_CUTOFF","Đổi hoặc hủy lịch trước giờ hẹn ít nhất hai giờ."); }
    private static void changeable(Appointment a) { if(!CHANGEABLE.contains(a.status())) throw ApiException.rule("INVALID_TRANSITION","Lịch đã tiếp nhận hoặc kết thúc, không thể đổi/hủy."); }
    private static void version(Appointment a,int expected) { if(a.version()!=expected) throw ApiException.conflict("VERSION_CONFLICT","Lịch vừa được cập nhật. Vui lòng tải lại."); }
    private static void requireReason(String text) { if(text==null || text.isBlank()) throw ApiException.rule("REASON_REQUIRED","Vui lòng nhập lý do hoặc kết quả sửa chữa."); }
    private static String hash(String payload) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(payload.getBytes(StandardCharsets.UTF_8))); }
        catch(java.security.NoSuchAlgorithmException ex) { throw new IllegalStateException(ex); }
    }
}
