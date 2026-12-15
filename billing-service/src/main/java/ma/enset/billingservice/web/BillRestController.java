package ma.enset.billingservice.web;

import ma.enset.billingservice.entities.Bill;
import ma.enset.billingservice.service.BillService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Facture complète, avec le client et le détail des produits. */
@RestController
@RequestMapping("/api/fullBill")
public class BillRestController {

    private final BillService billService;

    public BillRestController(BillService billService) {
        this.billService = billService;
    }

    @GetMapping("/{id}")
    public Bill fullBill(@PathVariable Long id) {
        return billService.getFullBill(id);
    }

    @GetMapping("/customer/{customerId}")
    public List<Bill> customerBills(@PathVariable Long customerId) {
        return billService.getCustomerBills(customerId);
    }
}
