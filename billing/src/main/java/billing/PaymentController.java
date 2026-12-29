package billing;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Оплата", description = "платежи за приёмы")
@RestController
@RequestMapping("/billing")
public class PaymentController {

    private final PaymentService service;

    public PaymentController(PaymentService service) {
        this.service = service;
    }

    @Operation(summary = "списать оплату за приём", description = "возвращает платёж со статусом PAID или FAILED")
    @PostMapping("/payments")
    public Payment charge(@RequestBody PaymentRequest request) {
        return service.charge(request.appointmentId(), request.serviceId());
    }
}
