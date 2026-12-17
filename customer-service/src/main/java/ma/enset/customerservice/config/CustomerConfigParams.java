package ma.enset.customerservice.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Paramètres lus dans config-repo/customer-service.properties (customer.params.x et y).
 * Classe mutable (et non record) : après POST /actuator/refresh, Spring Cloud relie à nouveau
 * les propriétés avec les setters. Un record, immuable, garderait les anciennes valeurs.
 */
@ConfigurationProperties(prefix = "customer.params")
public class CustomerConfigParams {
    private int x;
    private int y;

    public int getX() { return x; }
    public void setX(int x) { this.x = x; }
    public int getY() { return y; }
    public void setY(int y) { this.y = y; }
}
