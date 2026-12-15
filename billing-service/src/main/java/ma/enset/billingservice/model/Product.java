package ma.enset.billingservice.model;

import lombok.Data;

/** Copie du modèle de inventory-service, reçue par OpenFeign. */
@Data
public class Product {
    private String id;
    private String name;
    private double price;
    private int quantity;
}
