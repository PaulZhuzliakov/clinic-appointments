package appointments;

import io.github.resilience4j.decorators.Decorators;
import io.github.resilience4j.ratelimiter.RateLimiter;
import io.github.resilience4j.ratelimiter.RateLimiterConfig;
import io.github.resilience4j.ratelimiter.RequestNotPermitted;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;

import java.time.Duration;

@Tag(name = "Запись на приём", description = "создание, оплата и отмена записи")
@RestController
@RequestMapping("/appointments")
public class AppointmentController {

    // запись - самая частая операция под нагрузкой, поэтому она ограничена: не больше 1000 запросов в секунду
    private final RateLimiter bookLimiter = RateLimiter.of("book", RateLimiterConfig.custom()
            .limitForPeriod(1000)
            .limitRefreshPeriod(Duration.ofSeconds(1))
            .timeoutDuration(Duration.ZERO)
            .build());

    private final AppointmentService service;

    public AppointmentController(AppointmentService service) {
        this.service = service;
    }

    @Operation(summary = "создать запись", description = "слот занят - 409")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Appointment book(@RequestBody BookRequest request) {
        return Decorators.ofSupplier(() -> service.book(request)).withRateLimiter(bookLimiter).get();
    }

    @Operation(summary = "оплатить запись", description = "после оплаты запись подтверждена. Billing не ответил - 502")
    @PostMapping("/{id}/pay")
    public Appointment pay(@PathVariable long id) {
        return service.pay(id);
    }

    @Operation(summary = "отменить запись")
    @PostMapping("/{id}/cancel")
    public Appointment cancel(@PathVariable long id) {
        return service.cancel(id);
    }

    @Operation(summary = "запись по id")
    @GetMapping("/{id}")
    public Appointment get(@PathVariable long id) {
        return service.get(id);
    }

    // лимит исчерпан: 429 с подсказкой повторить через секунду
    @ExceptionHandler(RequestNotPermitted.class)
    public ResponseEntity<String> tooManyRequests() {
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .header("Retry-After", "1")
                .body("too many booking requests, retry later");
    }

    // сосед ответил ошибкой или не ответил вовсе: его код и сообщение уходят пациенту
    @ExceptionHandler({HttpClientErrorException.class, ResourceAccessException.class})
    public ResponseEntity<String> upstreamError(RuntimeException e) {
        HttpStatusCode status = e instanceof HttpClientErrorException clientError
                ? clientError.getStatusCode()
                : HttpStatus.BAD_GATEWAY;
        return ResponseEntity.status(status).body(e.getMessage());
    }
}
