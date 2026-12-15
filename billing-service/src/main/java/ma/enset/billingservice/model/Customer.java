package ma.enset.billingservice.model;

import lombok.Data;

/** Copie du modèle de customer-service, reçue par OpenFeign. */
@Data
public class Customer {
    private Long id;
    private String name;
    private String email;
}
