package vn.edu.ptit.garage.appointment;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;
import vn.edu.ptit.garage.auth.User;
import vn.edu.ptit.garage.catalog.ServiceItem;
import vn.edu.ptit.garage.common.ApiException;

@Repository
public class AppointmentRepository {
    private final JdbcTemplate jdbc;
    private static final String SELECT="""
        SELECT a.*,u.full_name AS customer_name,v.plate,CONCAT(v.brand,' ',v.model) AS vehicle_name,
        b.name AS bay_name,t.full_name AS technician_name FROM appointment a
        JOIN app_user u ON u.id=a.customer_id JOIN vehicle v ON v.id=a.vehicle_id
        JOIN bay b ON b.id=a.bay_id LEFT JOIN app_user t ON t.id=a.technician_id
        """;
    public AppointmentRepository(JdbcTemplate jdbc) { this.jdbc=jdbc; }
    private static Appointment map(ResultSet r,int n) throws SQLException {
        return new Appointment(r.getLong("id"),r.getString("code"),r.getLong("customer_id"),r.getString("customer_name"),r.getLong("vehicle_id"),r.getString("plate"),r.getString("vehicle_name"),r.getLong("bay_id"),r.getString("bay_name"),(Long)r.getObject("technician_id"),r.getString("technician_name"),r.getTimestamp("start_at").toInstant(),r.getTimestamp("end_at").toInstant(),r.getString("status"),r.getBigDecimal("estimated_total"),r.getString("note"),r.getString("repair_note"),r.getInt("version"),r.getTimestamp("created_at").toInstant());
    }
    public void lockSchedule() {
        // shortcut: one DB mutex serializes scheduling writes for this four-bay garage.
        // Split by resource with a fixed lock order when measured write throughput requires it.
        jdbc.queryForObject("SELECT id FROM scheduling_lock WHERE id=1 FOR UPDATE",Integer.class);
    }
    public Appointment find(long id) { return jdbc.query(SELECT+" WHERE a.id=?",AppointmentRepository::map,id).stream().findFirst().orElseThrow(ApiException::notFound); }
    public Appointment.Page list(User user,Instant start,Instant end,String status,int page,int size) {
        if(page<0 || page>1000 || size<1 || size>100) throw ApiException.rule("INVALID_PAGE","Trang hoặc kích thước trang không hợp lệ.");
        StringBuilder sql=new StringBuilder(SELECT+" WHERE 1=1");var args=new ArrayList<Object>();
        if(user.role().equals("CUSTOMER")) { sql.append(" AND a.customer_id=?");args.add(user.id()); }
        else if(user.role().equals("TECHNICIAN")) { sql.append(" AND a.technician_id=?");args.add(user.id()); }
        if(start!=null) { sql.append(" AND a.start_at>=? AND a.start_at<?");args.add(Timestamp.from(start));args.add(Timestamp.from(end)); }
        if(status!=null && !status.isBlank()) { sql.append(" AND a.status=?");args.add(status); }
        sql.append(" ORDER BY a.start_at DESC,a.id DESC LIMIT ? OFFSET ?");args.add(size+1);args.add(page*size);
        var rows=jdbc.query(sql.toString(),AppointmentRepository::map,args.toArray());
        return new Appointment.Page(rows.stream().limit(size).toList(),page,size,rows.size()>size);
    }
    public List<Appointment.Item> items(long id) {
        return jdbc.query("SELECT * FROM appointment_service WHERE appointment_id=? ORDER BY service_id",(r,n)->new Appointment.Item(r.getLong("service_id"),r.getString("name_snapshot"),r.getBigDecimal("price_snapshot"),r.getInt("duration_snapshot")),id);
    }
    public List<Appointment.History> history(long id,boolean customer) {
        return jdbc.query("SELECT h.*,u.full_name FROM appointment_history h JOIN app_user u ON u.id=h.actor_id WHERE h.appointment_id=? ORDER BY h.id",(r,n)->new Appointment.History(r.getLong("id"),customer?"Gara":r.getString("full_name"),r.getString("action"),r.getString("old_status"),r.getString("new_status"),customer?"":r.getString("detail"),r.getTimestamp("created_at").toInstant()),id);
    }
    public long insert(String code,long owner,long vehicle,long bay,Instant start,Instant end,List<ServiceItem> services,String note,long actor) {
        var total=services.stream().map(ServiceItem::price).reduce(java.math.BigDecimal.ZERO,java.math.BigDecimal::add);
        var keys=new GeneratedKeyHolder();
        jdbc.update(connection->{var ps=connection.prepareStatement("INSERT INTO appointment(code,customer_id,vehicle_id,bay_id,start_at,end_at,status,estimated_total,note,created_by) VALUES (?,?,?,?,?,?,'PENDING',?,?,?)",new String[]{"id"});
            ps.setString(1,code);ps.setLong(2,owner);ps.setLong(3,vehicle);ps.setLong(4,bay);ps.setTimestamp(5,Timestamp.from(start));ps.setTimestamp(6,Timestamp.from(end));ps.setBigDecimal(7,total);ps.setString(8,note);ps.setLong(9,actor);return ps;},keys);
        long id=keys.getKey().longValue();
        jdbc.batchUpdate("INSERT INTO appointment_service(appointment_id,service_id,name_snapshot,price_snapshot,duration_snapshot) VALUES (?,?,?,?,?)",services.stream().map(s->new Object[]{id,s.id(),s.name(),s.price(),s.durationMinutes()}).toList());
        return id;
    }
    public boolean bayFree(long bay,Instant start,Instant end,long excluding) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM bay_slot WHERE bay_id=? AND start_at>=? AND start_at<? AND appointment_id<>?",Integer.class,bay,Timestamp.from(start),Timestamp.from(end),excluding)==0;
    }
    public long chooseBay(Instant start,Instant end,long excluding) {
        return jdbc.query("SELECT b.id FROM bay b WHERE b.active=TRUE AND NOT EXISTS (SELECT 1 FROM bay_slot s WHERE s.bay_id=b.id AND s.start_at>=? AND s.start_at<? AND s.appointment_id<>?) ORDER BY b.id LIMIT 1",(r,n)->r.getLong(1),Timestamp.from(start),Timestamp.from(end),excluding).stream().findFirst()
            .orElseThrow(()->ApiException.conflict("SLOT_UNAVAILABLE","Khung giờ vừa hết chỗ. Vui lòng chọn giờ khác."));
    }
    public record Occupied(long bayId,Instant startAt) {}
    public List<Occupied> occupied(Instant start,Instant end) {
        return jdbc.query("SELECT bay_id,start_at FROM bay_slot WHERE start_at>=? AND start_at<?",(r,n)->new Occupied(r.getLong(1),r.getTimestamp(2).toInstant()),Timestamp.from(start),Timestamp.from(end));
    }
    public boolean vehicleFree(long vehicle,Instant start,Instant end,long excluding) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM bay_slot WHERE vehicle_id=? AND start_at>=? AND start_at<? AND appointment_id<>?",Integer.class,vehicle,Timestamp.from(start),Timestamp.from(end),excluding)==0;
    }
    public boolean technicianFree(long tech,Instant start,Instant end,long excluding) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM technician_slot WHERE technician_id=? AND start_at>=? AND start_at<? AND appointment_id<>?",Integer.class,tech,Timestamp.from(start),Timestamp.from(end),excluding)==0;
    }
    public void reserve(long appointment,long bay,long vehicle,Instant start,Instant end) {
        var rows=new ArrayList<Object[]>();for(Instant at=start;at.isBefore(end);at=at.plusSeconds(1800)) rows.add(new Object[]{bay,vehicle,Timestamp.from(at),appointment});
        jdbc.batchUpdate("INSERT INTO bay_slot(bay_id,vehicle_id,start_at,appointment_id) VALUES (?,?,?,?)",rows);
    }
    public void reserveTechnician(long appointment,long technician,Instant start,Instant end) {
        var rows=new ArrayList<Object[]>();for(Instant at=start;at.isBefore(end);at=at.plusSeconds(1800)) rows.add(new Object[]{technician,Timestamp.from(at),appointment});
        jdbc.batchUpdate("INSERT INTO technician_slot(technician_id,start_at,appointment_id) VALUES (?,?,?)",rows);
    }
    public void release(long id) { jdbc.update("DELETE FROM technician_slot WHERE appointment_id=?",id);jdbc.update("DELETE FROM bay_slot WHERE appointment_id=?",id); }
    public void releaseFuture(long id,Instant now) {
        jdbc.update("DELETE FROM technician_slot WHERE appointment_id=? AND start_at>=?",id,Timestamp.from(now));
        jdbc.update("DELETE FROM bay_slot WHERE appointment_id=? AND start_at>=?",id,Timestamp.from(now));
    }
    public void move(long id,long bay,Instant start,Instant end) {
        jdbc.update("UPDATE appointment SET bay_id=?,start_at=?,end_at=?,technician_id=NULL,status='PENDING',version=version+1,updated_at=CURRENT_TIMESTAMP WHERE id=?",bay,Timestamp.from(start),Timestamp.from(end),id);
    }
    public void status(long id,String status,String repairNote) {
        jdbc.update("UPDATE appointment SET status=?,repair_note=?,version=version+1,updated_at=CURRENT_TIMESTAMP WHERE id=?",status,repairNote,id);
    }
    public void assign(long id,long technician) {
        jdbc.update("DELETE FROM technician_slot WHERE appointment_id=?",id);
        jdbc.update("UPDATE appointment SET technician_id=?,version=version+1,updated_at=CURRENT_TIMESTAMP WHERE id=?",technician,id);
    }
    public void extend(long id,Instant end) { jdbc.update("UPDATE appointment SET end_at=?,version=version+1,updated_at=CURRENT_TIMESTAMP WHERE id=?",Timestamp.from(end),id); }
    public void event(long id,long actor,String action,String oldStatus,String newStatus,String detail) {
        jdbc.update("INSERT INTO appointment_history(appointment_id,actor_id,action,old_status,new_status,detail) VALUES (?,?,?,?,?,?)",id,actor,action,oldStatus,newStatus,detail);
    }
    public record Replay(String payloadHash,long appointmentId) {}
    public Optional<Replay> replay(long actor,String key) {
        return jdbc.query("SELECT payload_hash,appointment_id FROM idempotency_record WHERE actor_id=? AND request_key=?",(r,n)->new Replay(r.getString(1),r.getLong(2)),actor,key).stream().findFirst();
    }
    public void remember(long actor,String key,String hash,long id) { jdbc.update("INSERT INTO idempotency_record(actor_id,request_key,payload_hash,appointment_id) VALUES (?,?,?,?)",actor,key,hash,id); }
}
