package supportiq_api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;

public class TicketRequestDTO {

    @NotBlank(message = "Customer name cannot be empty")
    @Size(min = 2, max = 50, message = "Customer name must be between 2 and 50 characters")
    private String customerName;

    @NotBlank(message = "Issue cannot be empty")
    @Size(min = 5, max = 200, message = "Issue must be between 5 and 200 characters")
    private String issue;

    @NotBlank(message = "Priority cannot be empty")
    @Pattern(regexp = "Low|Medium|High",
            message = "Priority must be Low, Medium, or High")
    private String priority;

    public TicketRequestDTO() {
    }

    public TicketRequestDTO(String customerName, String issue, String priority) {
        this.customerName = customerName;
        this.issue = issue;
        this.priority = priority;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getIssue() {
        return issue;
    }

    public void setIssue(String issue) {
        this.issue = issue;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }
}