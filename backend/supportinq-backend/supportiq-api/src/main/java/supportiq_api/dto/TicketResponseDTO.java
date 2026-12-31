
package supportiq_api.dto;

// DTO used to send ticket information to the API client
public class TicketResponseDTO {

    private int ticketId;
    private String customerName;
    private String issue;
    private String priority;
    private String status;

    // Constructor
    public TicketResponseDTO(
            int ticketId,
            String customerName,
            String issue,
            String priority,
            String status) {

        this.ticketId = ticketId;
        this.customerName = customerName;
        this.issue = issue;
        this.priority = priority;
        this.status = status;
    }

    // Getters
    public int getTicketId() {
        return ticketId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getIssue() {
        return issue;
    }

    public String getPriority() {
        return priority;
    }

    public String getStatus() {
        return status;
    }
}
