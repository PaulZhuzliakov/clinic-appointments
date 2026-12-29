package billing;

import io.swagger.v3.oas.annotations.media.Schema;

public record PaymentRequest(@Schema(example = "1") long appointmentId,
                             @Schema(example = "1") long serviceId) {
}
