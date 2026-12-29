package appointments;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.time.LocalTime;

public record BookRequest(@Schema(example = "1") long doctorId,
                          @Schema(example = "1") long serviceId,
                          @Schema(example = "2028-05-20") LocalDate date,
                          @Schema(example = "09:30") LocalTime time,
                          @Schema(example = "Иван Петров") String patientName,
                          @Schema(example = "+79001234567") String patientPhone) {
}
