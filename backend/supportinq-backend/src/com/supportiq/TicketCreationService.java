package com.supportiq;

public class TicketCreationService {

    private NotificationService notificationService;

    public TicketCreationService(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    public void createTicket(String issueDescription) {

        System.out.println("Ticket created successfully!");
        System.out.println("Issue: " + issueDescription);

        notificationService.sendNotification(
                "Your ticket has been created: " + issueDescription
        );
    }
}