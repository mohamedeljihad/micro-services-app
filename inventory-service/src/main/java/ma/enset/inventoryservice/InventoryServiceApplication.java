package ma.enset.inventoryservice;

import ma.enset.inventoryservice.entities.Product;
import ma.enset.inventoryservice.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.List;
import java.util.UUID;

/** Étape 2 : le micro-service qui gère les produits. */
@SpringBootApplication
public class InventoryServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(InventoryServiceApplication.class, args);
    }

    @Bean
    CommandLineRunner start(ProductRepository productRepository) {
        return args -> {
            productRepository.saveAll(List.of(
                    Product.builder().id(UUID.randomUUID().toString()).name("Ordinateur portable").price(8500).quantity(12).build(),
                    Product.builder().id(UUID.randomUUID().toString()).name("Imprimante").price(1900).quantity(5).build(),
                    Product.builder().id(UUID.randomUUID().toString()).name("Smartphone").price(4200).quantity(30).build()));
            productRepository.findAll().forEach(p -> System.out.println(p.getId() + " " + p.getName()));
        };
    }
}
