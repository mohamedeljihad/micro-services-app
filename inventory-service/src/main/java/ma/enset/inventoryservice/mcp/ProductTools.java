package ma.enset.inventoryservice.mcp;

import ma.enset.inventoryservice.entities.Product;
import ma.enset.inventoryservice.repository.ProductRepository;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

/** Étape 9 : opérations du stock publiées comme outils MCP. */
@Component
public class ProductTools {

    private final ProductRepository productRepository;

    public ProductTools(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Tool(description = "Liste tous les produits avec leur prix et leur quantité en stock")
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    @Tool(description = "Renvoie un produit à partir de son identifiant")
    public Product getProductById(@ToolParam(description = "Identifiant du produit") String id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Produit " + id + " introuvable"));
    }

    @Tool(description = "Liste les produits dont la quantité en stock est inférieure à un seuil")
    public List<Product> getLowStockProducts(@ToolParam(description = "Seuil de quantité") int threshold) {
        return productRepository.findByQuantityLessThan(threshold);
    }

    @Tool(description = "Ajoute un produit au catalogue")
    public Product addProduct(@ToolParam(description = "Nom du produit") String name,
                              @ToolParam(description = "Prix unitaire") double price,
                              @ToolParam(description = "Quantité en stock") int quantity) {
        return productRepository.save(Product.builder()
                .id(UUID.randomUUID().toString()).name(name).price(price).quantity(quantity).build());
    }
}
