package ma.enset.billingservice.repository;

import ma.enset.billingservice.entities.Bill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import java.util.List;

/** Exposé sur /api/bills ; recherche : /api/bills/search/findByCustomerId?customerId=1 */
@RepositoryRestResource
public interface BillRepository extends JpaRepository<Bill, Long> {
    List<Bill> findByCustomerId(@Param("customerId") Long customerId);
}
