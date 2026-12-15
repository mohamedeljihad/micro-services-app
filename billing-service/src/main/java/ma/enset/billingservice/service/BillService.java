package ma.enset.billingservice.service;

import ma.enset.billingservice.entities.Bill;
import ma.enset.billingservice.feign.CustomerRestClient;
import ma.enset.billingservice.feign.ProductRestClient;
import ma.enset.billingservice.repository.BillRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/** Assemble une facture complète : la facture locale, le client et les produits obtenus par OpenFeign. */
@Service
public class BillService {

    private final BillRepository billRepository;
    private final CustomerRestClient customerRestClient;
    private final ProductRestClient productRestClient;

    public BillService(BillRepository billRepository, CustomerRestClient customerRestClient,
                       ProductRestClient productRestClient) {
        this.billRepository = billRepository;
        this.customerRestClient = customerRestClient;
        this.productRestClient = productRestClient;
    }

    public Bill getFullBill(Long id) {
        Bill bill = billRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Facture " + id + " introuvable"));
        return fill(bill);
    }

    public List<Bill> getCustomerBills(Long customerId) {
        return billRepository.findByCustomerId(customerId).stream().map(this::fill).toList();
    }

    private Bill fill(Bill bill) {
        bill.setCustomer(customerRestClient.findCustomerById(bill.getCustomerId()));
        bill.getProductItems().forEach(item ->
                item.setProduct(productRestClient.findProductById(item.getProductId())));
        return bill;
    }
}
