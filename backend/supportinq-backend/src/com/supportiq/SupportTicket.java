package com.supportiq;

public class SupportTicket {
    private int ticketId;
    private String customerName;
    private String issue;
    private String priority;
    private String status;

    @Override
    public String toString() {
        return "SupportTicket{" +
                "ticketId=" + ticketId +
                ", customerName='" + customerName + '\'' +
                ", issue='" + issue + '\'' +
                ", priority='" + priority + '\'' +
                ", status='" + status + '\'' +
                '}';
    }

    public SupportTicket(int ticketId, String customerName,
                         String issue, String priority, String status) {

        this.ticketId = ticketId;
        this.customerName = customerName;
        this.issue = issue;
        if (!setPriority(priority)) {
            throw new IllegalArgumentException("Invalid ticket priority");
        }
        this.status = status;
    }
    public SupportTicket(int ticketId, String customerName, String issue) {
        this.ticketId = ticketId;
        this.customerName = customerName;
        this.issue = issue;
        this.priority = "Medium";
        this.status = "Open";
    }

    void displayTicket() {

        System.out.println("Ticket ID: " + ticketId);
        System.out.println("Customer: " + customerName);
        System.out.println("Issue: " + issue);
        System.out.println("Priority: " + priority);
        System.out.println("Status: " + status);

    }
    public String getPriority() {
        return priority;
    }
    public int getTicketId() {
        return ticketId;
    }

    public boolean setPriority(String priority) {
        if (priority.equalsIgnoreCase("High") ||
                priority.equalsIgnoreCase("Medium") ||
                priority.equalsIgnoreCase("Low")) {

            this.priority = priority.substring(0, 1).toUpperCase()
                    + priority.substring(1).toLowerCase();
            return true;

        } else {
            System.out.println("Invalid priority! Use High, Medium, or Low.");
            return false;
        }
    }
    public void setStatus(String status) {
        this.status = status;
    }
    public String getStatus() {
        return status;
    }
}
