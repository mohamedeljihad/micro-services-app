package ma.enset.billingservice.entities;

import jakarta.persistence.*;
import lombok.*;
import ma.enset.billingservice.model.Customer;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/** Une facture appartient à un client (référencé par son id) et contient des lignes de produits. */
@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Bill {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Date billingDate;
    private Long customerId;

    @OneToMany(mappedBy = "bill", fetch = FetchType.EAGER)
    @Builder.Default
    private List<ProductItem> productItems = new ArrayList<>();

    /** Rempli via OpenFeign, non stocké : le client vit dans customer-service. */
    @Transient
    private Customer customer;
}
