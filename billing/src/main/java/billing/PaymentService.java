package billing;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.concurrent.Semaphore;

@Service
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);

    // не больше 20 одновременных оплат: остальные сразу получают отказ, очередь не копится
    private final Semaphore permits = new Semaphore(20);

    private final PaymentRepository payments;
    private final PriceRepository prices;

    public PaymentService(PaymentRepository payments, PriceRepository prices) {
        this.payments = payments;
        this.prices = prices;
    }

    /** Платёж по приёму один: повторный запрос не списывает деньги второй раз. */
    public Payment charge(long appointmentId, long serviceId) {
        if (!permits.tryAcquire()) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "too many concurrent payments");
        }
        try {
            Price price = prices.findById(serviceId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "no price for service " + serviceId));
            Optional<Payment> existing = payments.findByAppointmentId(appointmentId);
            if (existing.isPresent()) {
                return existing.get();
            }
            long start = System.nanoTime();
            Payment payment = payments.save(new Payment(appointmentId, serviceId, price.getPrice()));
            log.info("платёж за приём {}: PAID за {} мс", appointmentId, (System.nanoTime() - start) / 1_000_000);
            return payment;
        } finally {
            permits.release();
        }
    }
}
