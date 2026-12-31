
package supportiq_api;

// JPA imports
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.OneToMany;

// Jackson import to prevent JSON recursion
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.ArrayList;
import java.util.List;

// Marks this class as a database entity
@Entity
@Table(name = "customers")
public class Customer {

    // Primary key: automatically generated customer ID
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "customer_id")
    private int customerId;

    // Customer's name
    @Column(name = "customer_name")
    private String customerName;

    // Customer's email
    @Column(name = "email")
    private String email;

    // One customer can have many tickets
    @OneToMany(mappedBy = "customer")
    @JsonIgnore
    private List<Ticket> tickets = new ArrayList<>();

    // Default constructor required by JPA
    public Customer() {
    }

    // Parameterized constructor
    public Customer(String customerName, String email) {
        this.customerName = customerName;
        this.email = email;
    }

    // Getters and setters

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public List<Ticket> getTickets() {
        return tickets;
    }

    public void setTickets(List<Ticket> tickets) {
        this.tickets = tickets;
    }
}
