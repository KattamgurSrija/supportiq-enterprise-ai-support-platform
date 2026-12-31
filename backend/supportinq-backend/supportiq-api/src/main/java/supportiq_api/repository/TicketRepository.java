
package supportiq_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import supportiq_api.Ticket;

import java.util.List;

public interface TicketRepository extends JpaRepository<Ticket, Integer> {

    // Find tickets by status
    List<Ticket> findByStatusIgnoreCase(String status);

    // Find tickets by priority
    List<Ticket> findByPriorityIgnoreCase(String priority);

    // Search tickets using the customer's name
    List<Ticket> findByCustomer_CustomerNameContainingIgnoreCase(
            String customerName);
}
