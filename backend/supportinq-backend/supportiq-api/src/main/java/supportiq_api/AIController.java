
package supportiq_api.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import supportiq_api.service.AIService;
import supportiq_api.service.TicketService;
import supportiq_api.service.SupportAgentService;
import supportiq_api.service.ConversationMemoryService;

import supportiq_api.dto.TicketResponseDTO;

import java.util.Map;
import java.util.List;

@RestController
@RequestMapping("/api/ai")
public class AIController {

    private final AIService aiService;
    private final TicketService ticketService;
    private final SupportAgentService supportAgentService;
    private final ConversationMemoryService conversationMemoryService;

    // Constructor injection
    public AIController(
            AIService aiService,
            TicketService ticketService,
            SupportAgentService supportAgentService,
            ConversationMemoryService conversationMemoryService) {

        this.aiService = aiService;
        this.ticketService = ticketService;
        this.supportAgentService = supportAgentService;
        this.conversationMemoryService = conversationMemoryService;
    }

    // Existing AI suggestion endpoint
    @PostMapping("/suggest")
    public String getSuggestion(
            @RequestBody Map<String, String> request) {

        String issue = request.get("issue");

        return aiService.getSupportSuggestion(issue);
    }

    // Existing endpoint: AI suggestion for a database ticket
    @PostMapping("/tickets/{ticketId}/suggest")
    public ResponseEntity<String> getTicketSuggestion(
            @PathVariable int ticketId) {

        return ticketService.getTicketById(ticketId)
                .map(ticket -> ResponseEntity.ok(
                        aiService.getSupportSuggestion(ticket.getIssue())
                ))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Day 39: AI Agent endpoint
    @PostMapping("/agent/suggest")
    public String getAgentSuggestion(
            @RequestBody Map<String, String> request) {

        String issue = request.get("issue");

        return supportAgentService.processCustomerIssue(issue);
    }

    // Day 39: AI Agent using an existing database ticket
    @PostMapping("/agent/tickets/{ticketId}/suggest")
    public ResponseEntity<String> getAgentTicketSuggestion(
            @PathVariable int ticketId) {

        return ticketService.getTicketById(ticketId)
                .map(ticket -> ResponseEntity.ok(
                        supportAgentService.processCustomerIssue(
                                ticket.getIssue()
                        )
                ))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Day 41: AI Agent with conversation memory
    @PostMapping("/agent/conversation/{conversationId}/suggest")
    public String getConversationSuggestion(
            @PathVariable String conversationId,
            @RequestBody Map<String, String> request) {

        String issue = request.get("issue");

        return supportAgentService.processConversation(
                conversationId,
                issue
        );
    }

    // Day 41: Retrieve conversation history
    @GetMapping("/agent/conversation/{conversationId}/history")
    public List<String> getConversationHistory(
            @PathVariable String conversationId) {

        return conversationMemoryService.getConversationHistory(
                conversationId
        );
    }
}
