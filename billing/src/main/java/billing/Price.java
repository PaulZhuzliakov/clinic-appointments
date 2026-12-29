package billing;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

/** Цена услуги. id совпадает с id услуги в справочнике directory. */
@Entity
@Table(name = "prices")
public class Price {

    @Id
    private long serviceId;

    private BigDecimal price;

    public BigDecimal getPrice() {
        return price;
    }
}
