
package supportiq_api;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import supportiq_api.service.TicketService;
import supportiq_api.dto.TicketRequestDTO;
import supportiq_api.dto.TicketResponseDTO;

@RestController
public class HelloController {

    private final TicketService ticketService;

    // Constructor injection
    public HelloController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    // Basic endpoints

    @GetMapping("/hello")
    public String hello() {
        return "Hello! SupportIQ Spring Boot backend is working!";
    }

    @GetMapping("/about")
    public String about() {
        return "SupportIQ is an AI-powered support ticket management system!";
    }

    @GetMapping("/status")
    public String status() {
        return "SupportIQ backend is running successfully!";
    }

    @GetMapping("/greet")
    public String greet(
            @RequestParam(required = false, defaultValue = "Guest")
            String name) {

        return "Hello, " + name + "! Welcome to SupportIQ.";
    }

    @GetMapping("/ticket-info")
    public String ticketInfo(
            @RequestParam String customer,
            @RequestParam String issue) {

        return "Customer: " + customer + ", Issue: " + issue;
    }

    @GetMapping("/support")
    public String support(
            @RequestParam String customer,
            @RequestParam String priority) {

        return "Customer: " + customer + ", Priority: " + priority;
    }

    @GetMapping("/tickets/{id}")
    public String getTicketMessageById(@PathVariable int id) {
        return "You requested ticket ID: " + id;
    }

    @GetMapping("/customers/{name}")
    public String getCustomerByName(@PathVariable String name) {
        return "Customer name: " + name;
    }

    // Get all tickets
    @GetMapping("/api/tickets")
    public List<TicketResponseDTO> getAllTickets() {
        return ticketService.getAllTickets();
    }

    // Create a new ticket
    @PostMapping("/api/tickets")
    public ResponseEntity<TicketResponseDTO> createTicket(
            @Valid @RequestBody TicketRequestDTO request) {

        TicketResponseDTO newTicket =
                ticketService.createTicket(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(newTicket);
    }

    // Get ticket by ID
    @GetMapping("/api/tickets/{id}")
    public ResponseEntity<?> getTicketById(@PathVariable int id) {

        var ticket = ticketService.getTicketById(id);

        if (ticket.isPresent()) {
            return ResponseEntity.ok(ticket.get());
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Ticket not found with ID: " + id);
    }

    // Get tickets by status
    @GetMapping("/api/tickets/status")
    public List<TicketResponseDTO> getTicketsByStatus(
            @RequestParam String status) {

        return ticketService.getTicketsByStatus(status);
    }

    // Get tickets by priority
    @GetMapping("/api/tickets/priority")
    public List<TicketResponseDTO> getTicketsByPriority(
            @RequestParam String priority) {

        return ticketService.getTicketsByPriority(priority);
    }

    // Get all priorities
    @GetMapping("/api/tickets/priorities")
    public List<String> getAllPriorities() {
        return List.of("Low", "Medium", "High");
    }

    // Search tickets by customer name
    @GetMapping("/api/tickets/search")
    public List<TicketResponseDTO> searchTicketsByCustomer(
            @RequestParam String customerName) {

        return ticketService.searchTicketsByCustomer(customerName);
    }

    // Update ticket status
    @PutMapping("/api/tickets/{id}/status")
    public ResponseEntity<?> updateTicketStatus(
            @PathVariable int id,
            @RequestParam String status) {

        var ticket = ticketService.updateTicketStatus(id, status);

        if (ticket.isPresent()) {
            return ResponseEntity.ok(ticket.get());
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Ticket not found with ID: " + id);
    }

    // Delete ticket
    @DeleteMapping("/api/tickets/{id}")
    public ResponseEntity<?> deleteTicket(@PathVariable int id) {

        boolean deleted = ticketService.deleteTicket(id);

        if (deleted) {
            return ResponseEntity.ok(
                    "Ticket deleted successfully: " + id);
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Ticket not found with ID: " + id);
    }
}
