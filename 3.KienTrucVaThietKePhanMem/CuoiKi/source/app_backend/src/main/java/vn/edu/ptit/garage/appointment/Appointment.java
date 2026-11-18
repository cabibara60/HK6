package vn.edu.ptit.garage.appointment;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record Appointment(long id,String code,long customerId,String customerName,long vehicleId,String plate,String vehicleName,
    long bayId,String bayName,Long technicianId,String technicianName,Instant startAt,Instant endAt,String status,
    BigDecimal estimatedTotal,String note,String repairNote,int version,Instant createdAt) {
    public record Item(long serviceId,String name,BigDecimal price,int durationMinutes) {}
    public record History(long id,String actorName,String action,String oldStatus,String newStatus,String detail,Instant createdAt) {}
    public record Detail(Appointment appointment,List<Item> services,List<History> history) {}
    public record Page(List<Appointment> items,int page,int size,boolean hasNext) {}
    public record Available(Instant startAt,Instant endAt) {}
}
