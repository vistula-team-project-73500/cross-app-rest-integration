package FitTrack.Lite;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/external")
public class ExternalProductController {

    private final PartnerApiService partnerApiService;

    public ExternalProductController(PartnerApiService partnerApiService) {
        this.partnerApiService = partnerApiService;
    }

    @GetMapping("/products")
    public ResponseEntity<ExternalProductsResponse> getExternalProducts() {
        return ResponseEntity.ok(partnerApiService.fetchExternalProducts());
    }
}
