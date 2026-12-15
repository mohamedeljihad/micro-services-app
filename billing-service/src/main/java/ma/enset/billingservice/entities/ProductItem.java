package ma.enset.billingservice.entities;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.*;
import ma.enset.billingservice.model.Product;

/** Ligne de facture : un produit (référencé par son id), une quantité et un prix unitaire. */
@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ProductItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String productId;

    @ManyToOne
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private Bill bill;

    private int quantity;
    private double unitPrice;

    /** Rempli via OpenFeign, non stocké : le produit vit dans inventory-service. */
    @Transient
    private Product product;

    public double getAmount() {
        return quantity * unitPrice;
    }
}
