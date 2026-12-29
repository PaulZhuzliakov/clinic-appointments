package appointments;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AppointmentService {

    private static final Logger log = LoggerFactory.getLogger(AppointmentService.class);

    private final AppointmentRepository appointments;
    private final DirectoryClient directory;
    private final BillingClient billing;

    // своя метрика: сколько создано записей
    private final Counter created;

    public AppointmentService(AppointmentRepository appointments, DirectoryClient directory, BillingClient billing,
                              MeterRegistry registry) {
        this.appointments = appointments;
        this.directory = directory;
        this.billing = billing;
        this.created = Counter.builder("appointment.booked").register(registry);
    }

    public Appointment book(BookRequest request) {
        // врача или услуги нет в справочнике - directory ответит 404, он и уйдёт пациенту
        directory.doctor(request.doctorId());
        directory.service(request.serviceId());
        Appointment appointment;
        try {
            appointment = appointments.save(new Appointment(request));
        } catch (DataIntegrityViolationException e) {
            // уникальный индекс не даёт занять одно время у одного врача дважды
            throw new ResponseStatusException(HttpStatus.CONFLICT, "slot already booked");
        }
        created.increment();
        log.info("создан приём {} на {} {} у врача {}", appointment.getId(), request.date(), request.time(), request.doctorId());
        return appointment;
    }

    public Appointment pay(long id) {
        Appointment appointment = get(id);
        long start = System.nanoTime();
        billing.charge(id, appointment.getServiceId());
        log.info("оплата приёма {}: PAID за {} мс", id, (System.nanoTime() - start) / 1_000_000);
        appointment.setStatus("CONFIRMED");
        return appointments.save(appointment);
    }

    public Appointment cancel(long id) {
        Appointment appointment = get(id);
        appointment.setStatus("CANCELLED");
        return appointments.save(appointment);
    }

    public Appointment get(long id) {
        return appointments.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "appointment " + id + " not found"));
    }
}
