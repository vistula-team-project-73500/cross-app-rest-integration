package FitTrack.Lite;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductRepository repository;

    public ProductController(ProductRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts(@RequestParam(required = false) String name) {
        List<Product> products;
        if (name == null || name.isBlank()) {
            products = repository.findAll();
        } else {
            products = repository.findByNameContainingIgnoreCase(name.trim());
        }
        return ResponseEntity.ok(products);
    }

    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getStatistics() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalProducts", repository.count());
        stats.put("contributorStudentId", "73500");
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> createProduct(@RequestBody Product product) {
        String error = validate(product);
        if (error != null) {
            return ResponseEntity.badRequest().body(error);
        }
        normalize(product);
        Product saved = repository.save(product);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateProduct(@PathVariable Long id, @RequestBody Product updatedProduct) {
        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        String error = validate(updatedProduct);
        if (error != null) {
            return ResponseEntity.badRequest().body(error);
        }

        Product product = repository.findById(id).orElseThrow();
        product.setName(updatedProduct.getName().trim());
        product.setDescription(updatedProduct.getDescription() == null ? "" : updatedProduct.getDescription().trim());
        product.setPrice(updatedProduct.getPrice());
        product.setCategory(updatedProduct.getCategory() == null ? "" : updatedProduct.getCategory().trim());

        return ResponseEntity.ok(repository.save(product));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private void normalize(Product product) {
        product.setName(product.getName().trim());
        product.setDescription(product.getDescription() == null ? "" : product.getDescription().trim());
        product.setCategory(product.getCategory() == null ? "" : product.getCategory().trim());
    }

    private String validate(Product product) {
        if (product.getName() == null || product.getName().isBlank()) {
            return "Product name is required.";
        }
        if (product.getName().trim().length() > 120) {
            return "Product name must be 120 characters or fewer.";
        }
        if (product.getDescription() != null && product.getDescription().trim().length() > 500) {
            return "Description must be 500 characters or fewer.";
        }
        if (!Double.isFinite(product.getPrice()) || product.getPrice() < 0) {
            return "Price must be a valid non-negative number.";
        }
        if (product.getCategory() != null && product.getCategory().trim().length() > 80) {
            return "Category must be 80 characters or fewer.";
        }
        return null;
    }
}
