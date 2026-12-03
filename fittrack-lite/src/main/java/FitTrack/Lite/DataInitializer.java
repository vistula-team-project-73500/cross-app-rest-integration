package FitTrack.Lite;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner loadSampleProducts(ProductRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                repository.save(new Product("Wireless Mouse", "Ergonomic wireless mouse with USB receiver", 24.99, "Electronics"));
                repository.save(new Product("Mechanical Keyboard", "Compact mechanical keyboard with blue switches", 59.90, "Electronics"));
                repository.save(new Product("Water Bottle", "Reusable stainless steel bottle, 1L", 19.50, "Home"));
                repository.save(new Product("Notebook", "A5 dotted notebook, 160 pages", 7.99, "Stationery"));
            }
        };
    }
}
