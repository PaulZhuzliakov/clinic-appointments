package appointments;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class BillingClient {

    private final RestClient restClient;

    public BillingClient(RestClient.Builder builder, @Value("${billing.url}") String url) {
        this.restClient = builder.baseUrl(url).build();
    }

    public void charge(long appointmentId, long serviceId) {
        restClient.post().uri("/billing/payments")
                .body(new ChargeRequest(appointmentId, serviceId))
                .retrieve()
                .toBodilessEntity();
    }
}
