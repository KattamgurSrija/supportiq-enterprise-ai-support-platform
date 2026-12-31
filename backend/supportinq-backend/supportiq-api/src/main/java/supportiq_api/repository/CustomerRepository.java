
package supportiq_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import supportiq_api.Customer;

import java.util.Optional;

public interface CustomerRepository
        extends JpaRepository<Customer, Integer> {

    // Find a customer by name, ignoring uppercase/lowercase differences
    Optional<Customer> findByCustomerNameIgnoreCase(String customerName);
}
