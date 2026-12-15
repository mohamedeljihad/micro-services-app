package ma.enset.inventoryservice.repository;

import ma.enset.inventoryservice.entities.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import java.util.List;

/** Exposé par Spring Data REST sur /api/products. */
@RepositoryRestResource
public interface ProductRepository extends JpaRepository<Product, String> {
    List<Product> findByQuantityLessThan(int quantity);
}
