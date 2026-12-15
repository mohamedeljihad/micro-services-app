package ma.enset.billingservice;

import ma.enset.billingservice.entities.Bill;
import ma.enset.billingservice.entities.ProductItem;
import ma.enset.billingservice.feign.CustomerRestClient;
import ma.enset.billingservice.feign.ProductRestClient;
import ma.enset.billingservice.model.Customer;
import ma.enset.billingservice.model.Product;
import ma.enset.billingservice.repository.BillRepository;
import ma.enset.billingservice.repository.ProductItemRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;

import java.util.Collection;
import java.util.Date;
import java.util.Random;

/** Étape 7 : le service de facturation, qui interroge customer-service et inventory-service par OpenFeign. */
@SpringBootApplication
@EnableFeignClients
public class BillingServiceApplication {

    private static final Logger log = LoggerFactory.getLogger(BillingServiceApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(BillingServiceApplication.class, args);
    }

    /** Crée une facture par client, avec chaque produit du catalogue en quantité aléatoire. */
    @Bean
    CommandLineRunner start(BillRepository billRepository, ProductItemRepository productItemRepository,
                            CustomerRestClient customerRestClient, ProductRestClient productRestClient) {
        return args -> {
            try {
                Collection<Customer> customers = customerRestClient.getAllCustomers().getContent();
                Collection<Product> products = productRestClient.getAllProducts().getContent();
                Random random = new Random();
                customers.forEach(customer -> {
                    Bill bill = billRepository.save(Bill.builder()
                            .billingDate(new Date()).customerId(customer.getId()).build());
                    products.forEach(product -> productItemRepository.save(ProductItem.builder()
                            .bill(bill).productId(product.getId())
                            .quantity(1 + random.nextInt(5)).unitPrice(product.getPrice()).build()));
                });
                log.info("{} factures créées", billRepository.count());
            } catch (Exception e) {
                // Lancer customer-service et inventory-service avant billing-service
                log.warn("Jeu de factures non créé : customer-service ou inventory-service injoignable ({})", e.getMessage());
            }
        };
    }
}
