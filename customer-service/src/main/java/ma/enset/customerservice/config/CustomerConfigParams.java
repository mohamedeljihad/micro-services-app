package ma.enset.customerservice.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Paramètres lus dans config-repo/customer-service.properties (customer.params.x et y). */
@ConfigurationProperties(prefix = "customer.params")
public record CustomerConfigParams(int x, int y) {
}
