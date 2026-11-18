package vn.edu.ptit.garage.appointment;

import jakarta.validation.Valid;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import vn.edu.ptit.garage.auth.GaragePrincipal;

@RestController
@RequestMapping("/api/v1")
public class AppointmentController {
    private final AppointmentService service;

    public AppointmentController(AppointmentService service) {
        this.service = service;
    }

    @GetMapping("/availability")
    List<Appointment.Available> available(@AuthenticationPrincipal GaragePrincipal p, @RequestParam LocalDate date, @RequestParam List<Long> serviceIds) {
        return service.availability(p.user(), date, serviceIds);
    }

    @PostMapping("/appointments")
    ResponseEntity<Appointment> create(@AuthenticationPrincipal GaragePrincipal p,
                                       @Valid @RequestBody AppointmentInput.Create input,
                                       @RequestHeader(value = "Idempotency-Key", required = false) String key) {
        return created(service.create(p.user(), p.user().id(), input, key));
    }

    @PostMapping("/staff/appointments")
    ResponseEntity<Appointment> createStaff(@AuthenticationPrincipal GaragePrincipal p,
                                            @Valid @RequestBody AppointmentInput.StaffCreate input,
                                            @RequestHeader(value = "Idempotency-Key", required = false) String key) {
        return created(service.create(p.user(), input.customerId(), new AppointmentInput.Create(input.vehicleId(), input.serviceIds(), input.startAt(), input.note()), key));
    }

    private ResponseEntity<Appointment> created(AppointmentService.Created result) {
        return ResponseEntity.status(result.replayed() ? 200 : 201).body(result.appointment());
    }

    @GetMapping({"/appointments", "/staff/appointments", "/technician/appointments"})
    Appointment.Page list(@AuthenticationPrincipal GaragePrincipal p, @RequestParam(required = false) LocalDate date,
                          @RequestParam(required = false) String status, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return service.list(p.user(), date, status, page, size);
    }

    @GetMapping({"/appointments/{id}", "/staff/appointments/{id}", "/technician/appointments/{id}"})
    Appointment.Detail detail(@AuthenticationPrincipal GaragePrincipal p, @PathVariable long id) {
        return service.detail(p.user(), id);
    }

    @PatchMapping({"/appointments/{id}/reschedule", "/staff/appointments/{id}/reschedule"})
    Appointment reschedule(@AuthenticationPrincipal GaragePrincipal p, @PathVariable long id, @Valid @RequestBody AppointmentInput.Reschedule input) {
        return service.reschedule(p.user(), id, input);
    }

    @PostMapping({"/appointments/{id}/cancel", "/staff/appointments/{id}/cancel"})
    Appointment cancel(@AuthenticationPrincipal GaragePrincipal p, @PathVariable long id, @Valid @RequestBody AppointmentInput.Cancel input) {
        return service.cancel(p.user(), id, input);
    }

    @PatchMapping("/staff/appointments/{id}/assignment")
    Appointment assign(@AuthenticationPrincipal GaragePrincipal p, @PathVariable long id, @Valid @RequestBody AppointmentInput.Assignment input) {
        return service.assign(p.user(), id, input);
    }

    @PostMapping("/staff/appointments/{id}/transitions")
    Appointment transition(@AuthenticationPrincipal GaragePrincipal p, @PathVariable long id, @Valid @RequestBody AppointmentInput.Transition input) {
        return service.transition(p.user(), id, input);
    }

    @PatchMapping("/staff/appointments/{id}/extension")
    Appointment extend(@AuthenticationPrincipal GaragePrincipal p, @PathVariable long id, @Valid @RequestBody AppointmentInput.Extension input) {
        return service.extend(p.user(), id, input);
    }
}
