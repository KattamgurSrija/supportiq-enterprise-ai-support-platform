
package supportiq_api.service;

// Customer and Ticket entity classes
import supportiq_api.Customer;
import supportiq_api.Ticket;

// DTO classes
import supportiq_api.dto.TicketRequestDTO;
import supportiq_api.dto.TicketResponseDTO;

// Repository interfaces
import supportiq_api.repository.CustomerRepository;
import supportiq_api.repository.TicketRepository;

// Spring service annotation
import org.springframework.stereotype.Service;

// Java utility classes
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class TicketService {

    // Repositories
    private final TicketRepository ticketRepository;
    private final CustomerRepository customerRepository;

    // Constructor injection
    public TicketService(
            TicketRepository ticketRepository,
            CustomerRepository customerRepository) {

        this.ticketRepository = ticketRepository;
        this.customerRepository = customerRepository;
    }

    // Convert Ticket entity into TicketResponseDTO
    private TicketResponseDTO convertToDTO(Ticket ticket) {

        String customerName = ticket.getCustomer() != null
                ? ticket.getCustomer().getCustomerName()
                : "Unassigned";

        return new TicketResponseDTO(
                ticket.getTicketId(),
                customerName,
                ticket.getIssue(),
                ticket.getPriority(),
                ticket.getStatus()
        );
    }

    // Get all tickets
    public List<TicketResponseDTO> getAllTickets() {

        return ticketRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // Create a ticket and connect it to a customer
    public TicketResponseDTO createTicket(TicketRequestDTO request) {

        Customer customer = customerRepository
                .findByCustomerNameIgnoreCase(request.getCustomerName())
                .orElseGet(() -> {

                    Customer newCustomer = new Customer(
                            request.getCustomerName(),
                            null
                    );

                    return customerRepository.save(newCustomer);
                });

        Ticket ticket = new Ticket();

        ticket.setIssue(request.getIssue());
        ticket.setPriority(request.getPriority());
        ticket.setStatus("Open");

        ticket.setCustomer(customer);

        Ticket savedTicket = ticketRepository.save(ticket);

        return convertToDTO(savedTicket);
    }

    // Get ticket by ID
    public Optional<TicketResponseDTO> getTicketById(int ticketId) {

        return ticketRepository.findById(ticketId)
                .map(this::convertToDTO);
    }

    // Get tickets by status
    public List<TicketResponseDTO> getTicketsByStatus(String status) {

        return ticketRepository.findByStatusIgnoreCase(status)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // Get tickets by priority
    public List<TicketResponseDTO> getTicketsByPriority(String priority) {

        return ticketRepository.findByPriorityIgnoreCase(priority)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // Search tickets by customer name
    public List<TicketResponseDTO> searchTicketsByCustomerName(
            String customerName) {

        return ticketRepository
                .findByCustomer_CustomerNameContainingIgnoreCase(customerName)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // Compatibility method used by HelloController
    public List<TicketResponseDTO> searchTicketsByCustomer(
            String customerName) {

        return searchTicketsByCustomerName(customerName);
    }

    // Update ticket status with validation
    public Optional<TicketResponseDTO> updateTicketStatus(
            int ticketId, String status) {

        List<String> allowedStatuses =
                List.of("Open", "In Progress", "Resolved");

        if (status == null ||
                !allowedStatuses.contains(status.trim())) {

            throw new IllegalArgumentException(
                    "Invalid status. Allowed values: Open, In Progress, Resolved"
            );
        }

        return ticketRepository.findById(ticketId)
                .map(ticket -> {

                    ticket.setStatus(status.trim());

                    Ticket updatedTicket =
                            ticketRepository.save(ticket);

                    return convertToDTO(updatedTicket);
                });
    }

    // Delete ticket
    public boolean deleteTicket(int ticketId) {

        if (ticketRepository.existsById(ticketId)) {

            ticketRepository.deleteById(ticketId);

            return true;
        }

        return false;
    }
}
