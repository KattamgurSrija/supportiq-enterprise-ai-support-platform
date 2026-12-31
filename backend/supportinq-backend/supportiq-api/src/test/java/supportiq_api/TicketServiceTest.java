
package supportiq_api;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import supportiq_api.service.TicketService;
import supportiq_api.repository.TicketRepository;
import supportiq_api.repository.CustomerRepository;
import supportiq_api.dto.TicketRequestDTO;
import supportiq_api.dto.TicketResponseDTO;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TicketServiceTest {

    @Mock
    private TicketRepository ticketRepository;

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private TicketService ticketService;

    @Test
    void ticketServiceShouldBeCreated() {
        assertNotNull(ticketService);
    }

    @Test
    void shouldCreateTicketSuccessfully() {

        TicketRequestDTO request = new TicketRequestDTO(
                "Alice",
                "Cannot login to account",
                "High"
        );

        when(customerRepository.findByCustomerNameIgnoreCase("Alice"))
                .thenReturn(Optional.empty());

        when(customerRepository.save(any(Customer.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(ticketRepository.save(any(Ticket.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TicketResponseDTO response = ticketService.createTicket(request);

        assertNotNull(response);
        assertEquals("Alice", response.getCustomerName());
        assertEquals("Cannot login to account", response.getIssue());
        assertEquals("High", response.getPriority());
        assertEquals("Open", response.getStatus());

        verify(customerRepository).save(any(Customer.class));
        verify(ticketRepository).save(any(Ticket.class));
    }

    @Test
    void shouldUpdateTicketStatusSuccessfully() {

        // Arrange: create a customer
        Customer customer = new Customer("David", null);

        // Arrange: create an existing ticket
        Ticket ticket = new Ticket();
        ticket.setTicketId(103);
        ticket.setIssue("Unable to access dashboard");
        ticket.setPriority("High");
        ticket.setStatus("Open");
        ticket.setCustomer(customer);

        // Mock finding ticket 103
        when(ticketRepository.findById(103))
                .thenReturn(Optional.of(ticket));

        // Mock saving updated ticket
        when(ticketRepository.save(any(Ticket.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act: update status
        Optional<TicketResponseDTO> result =
                ticketService.updateTicketStatus(103, "In Progress");

        // Assert: verify response
        assertTrue(result.isPresent());
        assertEquals("In Progress", result.get().getStatus());
        assertEquals(103, result.get().getTicketId());

        // Verify repository save
        verify(ticketRepository).save(ticket);
    }
    @Test
    void shouldReturnEmptyWhenTicketDoesNotExist() {

        // Arrange
        when(ticketRepository.findById(999))
                .thenReturn(Optional.empty());

        // Act
        Optional<TicketResponseDTO> result =
                ticketService.updateTicketStatus(999, "Resolved");

        // Assert
        assertTrue(result.isEmpty());

        // Verify
        verify(ticketRepository).findById(999);
        verify(ticketRepository, never()).save(any(Ticket.class));
    }
    @Test
    void shouldRejectInvalidTicketStatus() {

        // Act and Assert
        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> ticketService.updateTicketStatus(103, "Waiting")
                );

        assertEquals(
                "Invalid status. Allowed values: Open, In Progress, Resolved",
                exception.getMessage()
        );

        // Verify database is not accessed
        verifyNoInteractions(ticketRepository);
    }
}
