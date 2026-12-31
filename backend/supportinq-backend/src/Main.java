package com.supportiq;

import java.util.ArrayList;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        ArrayList<SupportTicket> tickets = new ArrayList<>();

        // Create existing tickets
        SupportTicket ticket1 = new SupportTicket(
                101, "Alice", "Login issue", "Medium", "Open");

        SupportTicket ticket2 = new SupportTicket(
                102, "Bob", "Payment issue", "Medium", "Open");

        SupportTicket ticket3 = new SupportTicket(
                103, "Charlie", "Network issue", "Medium", "Open");

        tickets.add(ticket1);
        tickets.add(ticket2);
        tickets.add(ticket3);

        int choice;
        int nextTicketId = 104;

        do {
            System.out.println("\n===== SupportIQ Ticket Manager =====");
            System.out.println("1. Add Ticket");
            System.out.println("2. Display All Tickets");
            System.out.println("3. Search Ticket by ID");
            System.out.println("4. Search Tickets by Status");
            System.out.println("5. Search Tickets by Priority");
            System.out.println("6. Update Ticket Status");
            System.out.println("7. Exit");

            System.out.println("Enter your choice:");
            choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {

                // Add ticket
                case 1:
                    System.out.println("\nEnter customer name:");
                    String customerName = scanner.nextLine();

                    System.out.println("Enter issue:");
                    String issue = scanner.nextLine();

                    System.out.println("Enter priority (High, Medium, Low):");
                    String priority = scanner.nextLine();

                    SupportTicket newTicket = new SupportTicket(
                            nextTicketId, customerName, issue, priority, "Open");

                    tickets.add(newTicket);

                    System.out.println("\nTicket added successfully!");
                    System.out.println(newTicket);

                    nextTicketId++;
                    break;

                // Display all tickets
                case 2:
                    displayTickets(tickets);
                    break;

                // Search by ID
                case 3:
                    System.out.println("Enter ticket ID to search:");
                    int searchId = scanner.nextInt();
                    scanner.nextLine();

                    searchTicketById(tickets, searchId);
                    break;

                // Search by status
                case 4:
                    System.out.println("Enter status (Open, Resolved):");
                    String searchStatus = scanner.nextLine();

                    searchTicketsByStatus(tickets, searchStatus);
                    break;

                // Search by priority
                case 5:
                    System.out.println("Enter priority (High, Medium, Low):");
                    String searchPriority = scanner.nextLine();

                    searchTicketsByPriority(tickets, searchPriority);
                    break;

                // Update status
                case 6:
                    System.out.println("Enter ticket ID to update:");
                    int updateId = scanner.nextInt();
                    scanner.nextLine();

                    updateTicketStatus(tickets, updateId, scanner);
                    break;

                // Exit
                case 7:
                    System.out.println("Exiting SupportIQ...");
                    break;

                default:
                    System.out.println("Invalid choice! Please enter 1-7.");
            }

        } while (choice != 7);

        scanner.close();
    }

    // Display all tickets
    public static void displayTickets(ArrayList<SupportTicket> tickets) {

        System.out.println("\n--- All Support Tickets ---");

        for (SupportTicket ticket : tickets) {
            System.out.println(ticket);
        }
    }

    // Search ticket by ID
    public static void searchTicketById(ArrayList<SupportTicket> tickets, int searchId) {

        boolean found = false;

        for (SupportTicket ticket : tickets) {

            if (ticket.getTicketId() == searchId) {
                System.out.println("\nTicket found:");
                System.out.println(ticket);
                found = true;
                break;
            }
        }

        if (!found) {
            System.out.println("Ticket not found!");
        }
    }

    // Search tickets by status
    public static void searchTicketsByStatus(ArrayList<SupportTicket> tickets, String searchStatus) {

        boolean found = false;

        for (SupportTicket ticket : tickets) {

            if (ticket.getStatus().equalsIgnoreCase(searchStatus)) {
                System.out.println(ticket);
                found = true;
            }
        }

        if (!found) {
            System.out.println("No tickets found with status: " + searchStatus);
        }
    }

    // Search tickets by priority
    public static void searchTicketsByPriority(ArrayList<SupportTicket> tickets, String searchPriority) {

        boolean found = false;

        for (SupportTicket ticket : tickets) {

            if (ticket.getPriority().equalsIgnoreCase(searchPriority)) {
                System.out.println(ticket);
                found = true;
            }
        }

        if (!found) {
            System.out.println("No tickets found with priority: " + searchPriority);
        }
    }

    // Update ticket status
    public static void updateTicketStatus(ArrayList<SupportTicket> tickets, int updateId, Scanner scanner) {

        boolean found = false;

        for (SupportTicket ticket : tickets) {

            if (ticket.getTicketId() == updateId) {

                System.out.println("Ticket found:");
                System.out.println(ticket);

                System.out.println("Enter new status (Open, Resolved):");
                String newStatus = scanner.nextLine();

                ticket.setStatus(newStatus);

                System.out.println("\nTicket status updated successfully!");
                System.out.println(ticket);

                found = true;
                break;
            }
        }

        if (!found) {
            System.out.println("Ticket not found!");
        }
    }
}