package com.supportiq;
import java.util.ArrayList;
import java.util.Scanner;

public class SupportIQApplication {
    public static void main(String[] args) {

        greetCustomer();
        greetCustomer("Srija");
        greetCustomer("Rahul");
        greetCustomer("Priya");

        int total = getTotalTickets();

        System.out.println("Total tickets: " + total);

        int total_tickets = calculateTotal(3,4,2);
        System.out.println("Total tickets: " + total_tickets);

        String platform = getPlatformName();
        System.out.println("Platform: " + platform);

        boolean result = isHighPriority("High");
        System.out.println("Is this a high priority ticket? " + result);


        System.out.println("================================");
        System.out.println("       Welcome to SupportIQ");
        System.out.println("================================");

        System.out.println("Enterprise AI Support Platform");
        System.out.println("Backend: Java 21");
        System.out.println("Framework: Spring Boot (Coming Soon)");

        System.out.println("SupportIQ application started!");

        ArrayList<SupportTicket> tickets = new ArrayList<>();

        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter customer name: ");
        String customerName = scanner.nextLine();

        System.out.println("Customer Name: " + customerName);

        System.out.print("Enter ticket ID: ");
        int ticketId = scanner.nextInt();

        System.out.println("Ticket ID: " + ticketId);

        System.out.print("Enter issue description: ");
        scanner.nextLine(); // Consume the leftover newline
        String issue = scanner.nextLine();

        System.out.println("Issue: " + issue);

        System.out.print("Enter ticket priority (High/Medium/Low): ");
        String priority = scanner.nextLine();

        System.out.println("Priority: " + priority);

        try {
            SupportTicket newTicket = new SupportTicket(
                    ticketId,
                    customerName,
                    issue,
                    priority,
                    "Open"
            );

            tickets.add(newTicket);

            System.out.println("\nNew ticket created successfully!");
            newTicket.displayTicket();

        } catch (IllegalArgumentException e) {
            System.out.println("Please enter a valid priority.");
        }

        SupportTicket ticket1 = new SupportTicket(
                1001,
                "Srija",
                "My order is delayed",
                "High",
                "Open"
        );
        System.out.println("\n--- Customer 1st Support Ticket ---");

        System.out.println("Current Priority: " + ticket1.getPriority());

// Update priority
        ticket1.setPriority("Low");

        System.out.println("Updated Priority: " + ticket1.getPriority());

        ticket1.displayTicket();


        // Create second support ticket
        SupportTicket ticket2 = new SupportTicket(
                1002,
                "Rahul",
                "Payment failed",
                "Medium",
                "Open"
        );
        System.out.println("\n--- Second Support Ticket ---");
        ticket2.displayTicket();

        // Create third support ticket using overloaded constructor
        SupportTicket ticket3 = new SupportTicket(
                1003,
                "Priya",
                "Unable to login"
        );

        System.out.println("\n--- Third Support Ticket ---");
        ticket3.displayTicket();


        // Add tickets to the list
        tickets.add(ticket1);
        tickets.add(ticket2);
        tickets.add(ticket3);
        SupportTicket ticket4 = new SupportTicket(
                1004,
                "Anil",
                "Unable to track my order",
                "High",
                "Open"
        );

        tickets.add(ticket4);


        System.out.println("\nTotal tickets: " + tickets.size());
        displayAllTickets(tickets);

        System.out.println("\n========== SEARCH TICKET ==========");

        searchTicketById(tickets, 1002);

    }

    public static void greetCustomer() {
        System.out.println("Welcome to SupportIQ!");
        System.out.println("How can we help you today?");
    }
    public static void greetCustomer(String customerName) {
        System.out.println("Welcome to SupportIQ, " + customerName + "!");
    }
    public static int getTotalTickets() {
        return 5;
    }
    public static int calculateTotal(int high, int medium, int low) {
        return high + medium + low;
    }
    public static String getPlatformName() {
        return "SupportIQ";
    }
    public static boolean isHighPriority(String priority) {
        return priority.equalsIgnoreCase("High");
    }
    public static void displayAllTickets(ArrayList<SupportTicket> tickets) {

        System.out.println("\n========== ALL SUPPORT TICKETS ==========");

        for (SupportTicket ticket : tickets) {
            ticket.displayTicket();
            System.out.println("-----------------------------");
        }
    }
    public static void searchTicketById(
            ArrayList<SupportTicket> tickets, int searchId) {

        boolean found = false;

        for (SupportTicket ticket : tickets) {

            if (ticket.getTicketId() == searchId) {
                ticket.displayTicket();
                found = true;
            }
        }

        if (!found) {
            System.out.println("Ticket not found!");
        }
    }

}
