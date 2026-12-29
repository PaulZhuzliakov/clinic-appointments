package billing;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PaymentServiceTest {

    private final PaymentRepository payments = mock(PaymentRepository.class);
    private final PriceRepository prices = mock(PriceRepository.class);

    private final PaymentService service = new PaymentService(payments, prices);

    @Test
    void paidAppointmentIsNotChargedAgain() {
        // в базе уже есть платёж за приём 42, цена приёма - 1500
        Price reception = mock(Price.class);
        when(reception.getPrice()).thenReturn(new BigDecimal("1500"));
        when(prices.findById(1L)).thenReturn(Optional.of(reception));
        Payment paid = new Payment(42, 1, new BigDecimal("1500"));
        when(payments.findByAppointmentId(42L)).thenReturn(Optional.of(paid));

        // повторная оплата возвращает существующий платёж
        Payment payment = service.charge(42, 1);

        assertThat(payment).isSameAs(paid);
    }
}
