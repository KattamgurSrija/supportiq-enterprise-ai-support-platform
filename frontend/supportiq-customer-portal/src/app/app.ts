import { Component, ChangeDetectorRef } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Ticket } from './models/ticket';
import { TicketService } from './services/ticket.service';
import { AuthService } from './services/auth.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App {
  // Login fields
  username = '';
  password = '';
  loginError = '';
  loggedIn = false;

  // Ticket fields
  customerName = '';
  email = '';
  issue = '';
  priority = 'Medium';

  successMessage = '';
  errorMessage = '';
  loading = false;

  constructor(
    private ticketService: TicketService,
    private authService: AuthService,
    private cdr: ChangeDetectorRef,
  ) {}

  login(): void {
    this.loginError = '';

    if (!this.username.trim() || !this.password) {
      this.loginError = 'Please enter your username and password.';
      return;
    }

    this.authService.login(this.username, this.password).subscribe({
      next: () => {
        this.loggedIn = true;
        this.loginError = '';
        this.cdr.markForCheck();
      },
      error: () => {
        this.loginError = 'Invalid username or password.';
        this.cdr.markForCheck();
      },
    });
  }

  logout(): void {
    this.authService.logout();
    this.loggedIn = false;
    this.username = '';
    this.password = '';
    this.loginError = '';
    this.successMessage = '';
    this.errorMessage = '';
    this.cdr.markForCheck();
  }

  submitTicket(): void {
    if (!this.customerName.trim() || !this.email.trim() || !this.issue.trim()) {
      this.errorMessage = 'Please fill in all required fields.';
      this.successMessage = '';
      this.cdr.markForCheck();
      return;
    }

    const ticket: Ticket = {
      customerName: this.customerName,
      email: this.email,
      issue: this.issue,
      priority: this.priority,
      status: 'Open',
    };

    this.loading = true;
    this.successMessage = '';
    this.errorMessage = '';
    this.cdr.markForCheck();

    this.ticketService.createTicket(ticket).subscribe({
      next: (response) => {
        this.successMessage = `Ticket submitted successfully! Your ticket ID is ${response.ticketId}.`;

        this.errorMessage = '';
        this.loading = false;
        this.customerName = '';
        this.email = '';
        this.issue = '';
        this.priority = 'Medium';
        this.cdr.markForCheck();
      },
      error: () => {
        this.errorMessage = 'Unable to submit ticket. Please check the backend connection.';
        this.loading = false;
        this.cdr.markForCheck();
      },
    });
  }
}
