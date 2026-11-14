package vn.edu.sporthub.service;

import vn.edu.sporthub.dto.BookingRequest;
import vn.edu.sporthub.dto.BookingView;
import vn.edu.sporthub.dto.request.RentalRequest;
import vn.edu.sporthub.entity.Booking;
import vn.edu.sporthub.constant.enums.BookingStatus;
import vn.edu.sporthub.entity.EquipmentType;
import vn.edu.sporthub.repository.BookingRepository;
import vn.edu.sporthub.repository.CourtClosureRepository;
import vn.edu.sporthub.repository.CourtRepository;
import vn.edu.sporthub.repository.EquipmentRepository;
import vn.edu.sporthub.repository.RentalRepository;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.*;
import org.springframework.transaction.annotation.*;
import org.springframework.transaction.support.TransactionTemplate;

import vn.edu.sporthub.security.AccountPrincipal;
import vn.edu.sporthub.exception.ApiException;
import vn.edu.sporthub.repository.PaymentRepository;

import java.nio.charset.StandardCharsets;
import java.security.*;
import java.time.*;
import java.util.*;

@Service
public class BookingService {
    private final BookingRepository bookings;
    private final CourtRepository courts;
    private final CourtClosureRepository closures;
    private final EquipmentRepository equipment;
    private final RentalRepository rentals;
    private final PaymentRepository payments;
    private final Clock clock;
    private final TransactionTemplate tx;

    // DI: nhận dependency qua constructor.
    public BookingService(
            BookingRepository bookings,
            CourtRepository courts,
            CourtClosureRepository closures,
            EquipmentRepository equipment,
            RentalRepository rentals,
            PaymentRepository payments,
            Clock clock,
            PlatformTransactionManager manager) {
        this.bookings = bookings;
        this.courts = courts;
        this.closures = closures;
        this.equipment = equipment;
        this.rentals = rentals;
        this.payments = payments;
        this.clock = clock;
        tx = new TransactionTemplate(manager);
        tx.setIsolationLevel(TransactionDefinition.ISOLATION_READ_COMMITTED);
        tx.setTimeout(15);
    }

    public record Created(BookingView booking, boolean created) {}

    public Created create(AccountPrincipal actor, BookingRequest request) {
        if (!request.rentalItems().isEmpty())
            throw ApiException.badRequest("Vui lòng thuê dụng cụ tại mục Thuê dụng cụ riêng.");
        return createOrder(actor, request);
    }

    public Created createRental(AccountPrincipal actor, RentalRequest request) {
        return createOrder(actor, new BookingRequest(null, request.startsAt(), request.rentalItems(), request.requestKey()));
    }

    private Created createOrder(AccountPrincipal actor, BookingRequest request) {
        var items = new TreeMap<Long, Integer>();
        for (var item : request.rentalItems())
            if (items.putIfAbsent(item.equipmentTypeId(), item.quantity()) != null)
                throw ApiException.badRequest("Mỗi loại dụng cụ chỉ xuất hiện một lần.");
        var start = request.startsAt().toInstant();
        var end = start.plusSeconds(3600);
        String fingerprint = fingerprint(request.courtId() + "|" + start + "|" + items);
        try {
            return tx.execute(
                    t -> {
                        var previous =
                                bookings.findByCustomerIdAndRequestKey(
                                        actor.id(), request.requestKey());
                        if (previous.isPresent()) return replay(previous.get(), fingerprint, actor);
                        var court = request.courtId() == null ? null :
                                courts.lockById(request.courtId())
                                        .orElseThrow(ApiException::notFound);
                        var selected = new LinkedHashMap<EquipmentType, Integer>();
                        items.forEach(
                                (id, q) ->
                                        selected.put(
                                                equipment
                                                        .lockById(id)
                                                        .orElseThrow(ApiException::notFound),
                                                q));
                        previous =
                                bookings.findByCustomerIdAndRequestKey(
                                        actor.id(), request.requestKey());
                        if (previous.isPresent()) return replay(previous.get(), fingerprint, actor);
                        var now = clock.instant();
                        BookingPolicy.validateSlot(start, now);
                        if (court != null && (!court.isActive()
                                || !closures.overlapping(court.getId(), start, end).isEmpty()
                                || !bookings.overlapping(court.getId(), start, end).isEmpty()))
                            throw ApiException.conflict(
                                    "COURT_UNAVAILABLE",
                                    "Sân không còn trống trong khung giờ này.");
                        var reserved = usage(rentals.reserved(start, end));
                        selected.forEach(
                                (type, q) -> {
                                    if (!type.isActive()
                                            || reserved.getOrDefault(type.getId(), 0L) + q
                                                    > type.getTotalQuantity())
                                        throw ApiException.conflict(
                                                "EQUIPMENT_UNAVAILABLE",
                                                "Không đủ dụng cụ: " + type.getName());
                                });
                        var booking =
                                bookings.saveAndFlush(
                                        Booking.confirm(
                                                actor.id(),
                                                court,
                                                start,
                                                request.requestKey(),
                                                fingerprint,
                                                selected,
                                                now));
                        return new Created(view(booking, actor), true);
                    });
        } catch (DataIntegrityViolationException ex) {
            // Unique conflict đã rollback; lần đọc mới không dùng transaction PostgreSQL bị lỗi.
            if (!constraint(ex, "uq_booking_request")) throw ex;
            return tx.execute(
                    t ->
                            replay(
                                    bookings.findByCustomerIdAndRequestKey(
                                                    actor.id(), request.requestKey())
                                            .orElseThrow(() -> ex),
                                    fingerprint,
                                    actor));
        }
    }

    private Created replay(Booking b, String fingerprint, AccountPrincipal actor) {
        if (!b.getRequestFingerprint().equals(fingerprint))
            throw ApiException.conflict(
                    "REQUEST_KEY_REUSED", "Yêu cầu đã được gửi với nội dung khác.");
        return new Created(view(b, actor), false);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED, timeout = 15)
    public BookingView cancel(AccountPrincipal actor, Long id, String reason) {
        var b = lockResources(id);
        authorize(actor, b);
        b.require(BookingStatus.CONFIRMED);
        if (payments.existsByBookingIdAndCollectedAtIsNotNull(id))
            throw ApiException.conflict("ALREADY_PAID", "Không thể hủy đơn đã thu tiền.");
        if (!actor.admin() && payments.findByBookingId(id).filter(p -> p.getCollectedAt() == null).isPresent())
            throw ApiException.conflict("SEPAY_PENDING", "Đơn đang chờ kết quả thanh toán SePay.");
        if (!actor.admin() && !BookingPolicy.canCancel(b.getStartsAt(), clock.instant()))
            throw ApiException.conflict(
                    "CANCELLATION_CLOSED", "Chỉ được hủy trước giờ đặt ít nhất 120 phút.");
        if (actor.admin() && (reason == null || reason.isBlank()))
            throw ApiException.badRequest("Cần nhập lý do hủy.");
        b.cancel(reason == null ? null : reason.trim(), clock.instant());
        return view(b, actor);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED, timeout = 15)
    public BookingView checkIn(AccountPrincipal actor, Long id) {
        var b = lockResources(id);
        if (b.getStatus() == BookingStatus.CHECKED_IN) return view(b, actor);
        b.require(BookingStatus.CONFIRMED);
        if (!BookingPolicy.canCheckIn(b.getStartsAt(), b.getEndsAt(), clock.instant()))
            throw ApiException.conflict(
                    "CHECK_IN_WINDOW",
                    "Chỉ nhận sân hoặc dụng cụ từ 15 phút trước giờ đặt đến trước giờ kết thúc.");
        if (b.getCourtId() != null && bookings.existsByCourtIdAndStatus(b.getCourtId(), BookingStatus.CHECKED_IN))
            throw ApiException.conflict("COURT_OCCUPIED", "Sân đang có khách sử dụng.");
        var outstanding = usage(rentals.outstanding());
        for (var r : b.getRentals()) {
            var type =
                    equipment.findById(r.getEquipmentTypeId()).orElseThrow(ApiException::notFound);
            if (type.getTotalQuantity() - outstanding.getOrDefault(type.getId(), 0L)
                    < r.getQuantity())
                throw ApiException.conflict(
                        "EQUIPMENT_NOT_RETURNED", "Chưa đủ dụng cụ thực tế để giao.");
        }
        b.checkIn(clock.instant());
        return view(b, actor);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED, timeout = 15)
    public BookingView returnEquipment(AccountPrincipal actor, Long id) {
        var b = lockResources(id);
        b.returnEquipment();
        return view(b, actor);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED, timeout = 15)
    public BookingView complete(AccountPrincipal actor, Long id) {
        var b = lockResources(id);
        if (b.getStatus() != BookingStatus.COMPLETED)
            b.complete(payments.existsByBookingIdAndCollectedAtIsNotNull(id), clock.instant());
        return view(b, actor);
    }

    private Booking lockResources(Long id) {
        // Projection trước khóa: không đưa Booking cũ vào persistence context.
        var ids = bookings.lockIds(id).orElseThrow(ApiException::notFound);
        if (ids.getCourtId() != null)
            courts.lockById(ids.getCourtId()).orElseThrow(ApiException::notFound);
        rentals.equipmentIds(id)
                .forEach(e -> equipment.lockById(e).orElseThrow(ApiException::notFound));
        return bookings.lockById(id).orElseThrow(ApiException::notFound);
    }

    static void authorize(AccountPrincipal actor, Booking b) {
        if (!actor.admin() && !b.getCustomerId().equals(actor.id())) throw ApiException.notFound();
    }

    private BookingView view(Booking b, AccountPrincipal actor) {
        var payment = payments.findByBookingId(b.getId());
        boolean paid = payment.filter(p -> p.getCollectedAt() != null).isPresent();
        boolean pending = payment.filter(p -> p.getCollectedAt() == null).isPresent();
        return BookingView.from(b, paid, pending, actor, clock.instant());
    }

    private static Map<Long, Long> usage(List<RentalRepository.Usage> rows) {
        var map = new HashMap<Long, Long>();
        rows.forEach(r -> map.put(r.getEquipmentTypeId(), r.getQuantity()));
        return map;
    }

    private static String fingerprint(String canonical) {
        try {
            return HexFormat.of()
                    .formatHex(
                            MessageDigest.getInstance("SHA-256")
                                    .digest(canonical.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private static boolean constraint(Throwable e, String name) {
        for (Throwable cause = e; cause != null; cause = cause.getCause())
            if (cause.getMessage() != null && cause.getMessage().contains(name)) return true;
        return false;
    }
}
