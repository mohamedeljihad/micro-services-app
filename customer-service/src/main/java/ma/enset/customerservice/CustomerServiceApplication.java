package ma.enset.customerservice;

import ma.enset.customerservice.config.CustomerConfigParams;
import ma.enset.customerservice.entities.Customer;
import ma.enset.customerservice.repository.CustomerRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

import java.util.List;

/** Étape 1 : le micro-service qui gère les clients. */
@SpringBootApplication
@EnableConfigurationProperties(CustomerConfigParams.class)
public class CustomerServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CustomerServiceApplication.class, args);
    }

    @Bean
    CommandLineRunner start(CustomerRepository customerRepository) {
        return args -> {
            customerRepository.saveAll(List.of(
                    Customer.builder().name("Mohammed").email("mohammed@gmail.com").build(),
                    Customer.builder().name("Salma").email("salma@gmail.com").build(),
                    Customer.builder().name("Karim").email("karim@gmail.com").build()));
            customerRepository.findAll().forEach(c -> System.out.println(c.getId() + " " + c.getName()));
        };
    }
}
