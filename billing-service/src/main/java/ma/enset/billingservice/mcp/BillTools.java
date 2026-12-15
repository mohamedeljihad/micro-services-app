package ma.enset.billingservice.mcp;

import ma.enset.billingservice.entities.Bill;
import ma.enset.billingservice.service.BillService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

/** Étape 9 : les factures accessibles à l'agent IA. */
@Component
public class BillTools {

    private final BillService billService;

    public BillTools(BillService billService) {
        this.billService = billService;
    }

    @Tool(description = "Renvoie une facture complète : client, produits, quantités, prix unitaires et montants")
    public Bill getBillById(@ToolParam(description = "Identifiant de la facture") Long id) {
        return billService.getFullBill(id);
    }

    @Tool(description = "Liste les factures complètes d'un client")
    public List<Bill> getCustomerBills(@ToolParam(description = "Identifiant du client") Long customerId) {
        return billService.getCustomerBills(customerId);
    }
}
