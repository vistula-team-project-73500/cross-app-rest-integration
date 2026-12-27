package FitTrack.Lite;

import java.time.Duration;
import java.util.Collections;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class PartnerApiService {

    private final RestClient restClient;
    private final String partnerBaseUrl;
    private final String productsPath;

    public PartnerApiService(
            @Value("${partner.api.base-url:}") String partnerBaseUrl,
            @Value("${partner.api.products-path:/api/products}") String productsPath) {
        String resolvedBaseUrl = partnerBaseUrl == null ? "" : partnerBaseUrl.trim();
        if (resolvedBaseUrl.isBlank()) {
            resolvedBaseUrl = "https://cross-application-rest-api-integration.onrender.com";
        }
        this.partnerBaseUrl = resolvedBaseUrl;
        this.productsPath = productsPath == null || productsPath.isBlank() ? "/api/products" : productsPath.trim();

        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(5));
        requestFactory.setReadTimeout(Duration.ofSeconds(5));

        RestClient.Builder configured = RestClient.builder().requestFactory(requestFactory);
        if (!this.partnerBaseUrl.isBlank()) {
            configured = configured.baseUrl(this.partnerBaseUrl);
        }
        this.restClient = configured.build();
    }

    public ExternalProductsResponse fetchExternalProducts() {
        if (partnerBaseUrl.isBlank()) {
            return new ExternalProductsResponse(
                    "partner",
                    false,
                    Collections.emptyList(),
                    "Partner API base URL is not configured. Set PARTNER_API_BASE_URL."
            );
        }

        try {
            List<ExternalProduct> items = restClient.get()
                    .uri(productsPath)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<ExternalProduct>>() {});

            if (items == null) {
                items = Collections.emptyList();
            }

            return new ExternalProductsResponse(
                    "partner",
                    true,
                    items,
                    "External products loaded successfully."
            );
        } catch (Exception ex) {
            return new ExternalProductsResponse(
                    "partner",
                    false,
                    Collections.emptyList(),
                    "External supplier API is temporarily unavailable: " + ex.getClass().getSimpleName()
            );
        }
    }
}
