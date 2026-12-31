import { Component, OnInit, signal, computed } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { Ticket } from './models/ticket';
import { TicketService } from './services/ticket.service';
import { AiService, AIResponse } from './services/ai.service';
import { AuthService } from './services/auth.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App implements OnInit {
  // Login properties
  username = '';
  password = '';
  loginError = '';
  loggedIn = signal(false);
  loginLoading = signal(false);

  // Ticket properties
  tickets = signal<Ticket[]>([]);
  openTickets = signal(0);
  resolvedTickets = signal(0);
  loading = signal(true);
  errorMessage = signal('');

  // Ticket filters
  searchTerm = signal('');
  statusFilter = signal('All');
  priorityFilter = signal('All');

  filteredTickets = computed(() => {
    const search = this.searchTerm().toLowerCase().trim();
    const status = this.statusFilter();
    const priority = this.priorityFilter();

    return this.tickets().filter((ticket) => {
      const matchesSearch =
        (ticket.customerName ?? '').toLowerCase().includes(search) ||
        (ticket.issue ?? '').toLowerCase().includes(search);

      const matchesStatus = status === 'All' || ticket.status === status;

      const matchesPriority = priority === 'All' || ticket.priority === priority;

      return matchesSearch && matchesStatus && matchesPriority;
    });
  });

  // AI properties
  aiResponse = signal<AIResponse | null>(null);
  aiLoading = signal(false);
  aiError = signal('');

  constructor(
    private ticketService: TicketService,
    private aiService: AiService,
    private authService: AuthService,
  ) {}

  ngOnInit(): void {
    console.log('SupportIQ application initialized');

    this.loggedIn.set(this.authService.isLoggedIn());

    if (this.loggedIn()) {
      this.loadTickets();
    } else {
      this.loading.set(false);
    }
  }

  // AGENT LOGIN
  login(): void {
    console.log('LOGIN BUTTON CLICKED');

    this.loginError = '';

    if (!this.username.trim() || !this.password.trim()) {
      this.loginError = 'Please enter username and password.';
      return;
    }

    this.loginLoading.set(true);

    console.log('Sending agent login request...');

    this.authService.login(this.username.trim(), this.password).subscribe({
      next: (response) => {
        console.log('Agent login successful:', response);

        this.loggedIn.set(true);
        this.loginLoading.set(false);

        this.username = '';
        this.password = '';

        this.loadTickets();
      },

      error: (error) => {
        console.error('Agent login failed:', error);

        this.loginError = 'Login failed. Please check your credentials and backend connection.';

        this.loginLoading.set(false);
      },
    });
  }

  // AGENT LOGOUT
  logout(): void {
    console.log('Agent logged out');

    this.authService.logout();

    this.loggedIn.set(false);

    this.username = '';
    this.password = '';
    this.loginError = '';

    this.tickets.set([]);
    this.openTickets.set(0);
    this.resolvedTickets.set(0);

    this.aiResponse.set(null);
    this.aiError.set('');

    this.loading.set(false);
  }

  // LOAD TICKETS
  loadTickets(): void {
    console.log('Calling Spring Boot API...');

    this.loading.set(true);
    this.errorMessage.set('');

    this.ticketService.getTickets().subscribe({
      next: (data) => {
        console.log('Tickets received from backend:', data);

        this.tickets.set(data);

        this.openTickets.set(data.filter((ticket) => ticket.status === 'Open').length);

        this.resolvedTickets.set(data.filter((ticket) => ticket.status === 'Resolved').length);

        this.loading.set(false);

        console.log(
          'Dashboard counts:',
          this.tickets().length,
          this.openTickets(),
          this.resolvedTickets(),
        );
      },

      error: (error) => {
        console.error('Angular HTTP error:', error);

        this.errorMessage.set('Unable to load tickets. Please check the API connection.');

        this.loading.set(false);
      },
    });
  }

  // SEARCH
  onSearch(event: Event): void {
    const value = (event.target as HTMLInputElement).value;
    this.searchTerm.set(value);
  }

  // STATUS FILTER
  onStatusChange(event: Event): void {
    const value = (event.target as HTMLSelectElement).value;
    this.statusFilter.set(value);
  }

  // PRIORITY FILTER
  onPriorityChange(event: Event): void {
    const value = (event.target as HTMLSelectElement).value;
    this.priorityFilter.set(value);
  }

  // AI ASSISTANT
  askAI(issue: string): void {
    if (!issue.trim()) {
      this.aiError.set('Please enter a customer issue first.');
      this.aiResponse.set(null);
      return;
    }

    this.aiLoading.set(true);
    this.aiError.set('');
    this.aiResponse.set(null);

    const conversationId = 'angular-session-' + Date.now();

    console.log('Sending issue to SupportIQ AI:', issue);

    this.aiService.getSuggestion(conversationId, issue).subscribe({
      next: (response) => {
        console.log('AI response received:', response);

        this.aiResponse.set(response);
        this.aiLoading.set(false);
      },

      error: (error) => {
        console.error('AI request failed:', error);

        this.aiError.set('Unable to get an AI suggestion. Please check the backend and Ollama.');

        this.aiLoading.set(false);
      },
    });
  }

  // UPDATE TICKET STATUS
  updateStatus(ticketId: number, event: Event): void {
    const status = (event.target as HTMLSelectElement).value;

    this.ticketService.updateTicketStatus(ticketId, status).subscribe({
      next: (updatedTicket) => {
        console.log('Ticket status updated:', updatedTicket);

        this.tickets.update((currentTickets) =>
          currentTickets.map((ticket) => (ticket.ticketId === ticketId ? updatedTicket : ticket)),
        );

        this.openTickets.set(this.tickets().filter((ticket) => ticket.status === 'Open').length);

        this.resolvedTickets.set(
          this.tickets().filter((ticket) => ticket.status === 'Resolved').length,
        );
      },

      error: (error) => {
        console.error('Status update failed:', error);

        alert('Unable to update ticket status. Please try again.');

        this.loadTickets();
      },
    });
  }
}
