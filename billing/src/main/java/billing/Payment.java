package billing;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "payments")
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    private long appointmentId;
    private long serviceId;
    private BigDecimal amount;

    public Payment() {
    }

    public Payment(long appointmentId, long serviceId, BigDecimal amount) {
        this.appointmentId = appointmentId;
        this.serviceId = serviceId;
        this.amount = amount;
    }

    public long getId() {
        return id;
    }

    public long getAppointmentId() {
        return appointmentId;
    }

    public long getServiceId() {
        return serviceId;
    }

    public BigDecimal getAmount() {
        return amount;
    }
}
