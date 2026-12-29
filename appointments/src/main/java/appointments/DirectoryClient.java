package appointments;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class DirectoryClient {

    private final RestClient restClient;

    public DirectoryClient(RestClient.Builder builder, @Value("${directory.url}") String url) {
        this.restClient = builder.baseUrl(url).build();
    }

    // несуществующий id directory отвечает 404, он и уходит пациенту
    public void doctor(long id) {
        restClient.get().uri("/doctors/{id}", id).retrieve().toBodilessEntity();
    }

    public void service(long id) {
        restClient.get().uri("/services/{id}", id).retrieve().toBodilessEntity();
    }
}
