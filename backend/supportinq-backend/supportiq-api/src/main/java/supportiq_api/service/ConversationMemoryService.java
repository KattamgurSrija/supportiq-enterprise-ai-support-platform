
package supportiq_api.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import supportiq_api.entity.ConversationMessage;
import supportiq_api.repository.ConversationMessageRepository;

import java.util.ArrayList;
import java.util.List;

@Service
public class ConversationMemoryService {

    private final ConversationMessageRepository repository;

    // Constructor injection
    public ConversationMemoryService(
            ConversationMessageRepository repository) {
        this.repository = repository;
    }

    // Save a customer message in PostgreSQL
    public void saveCustomerMessage(
            String conversationId,
            String message) {

        ConversationMessage conversationMessage =
                new ConversationMessage(
                        conversationId,
                        "CUSTOMER",
                        message
                );

        repository.save(conversationMessage);
    }

    // Save an AI response in PostgreSQL
    public void saveAIResponse(
            String conversationId,
            String response) {

        ConversationMessage conversationMessage =
                new ConversationMessage(
                        conversationId,
                        "AI",
                        response
                );

        repository.save(conversationMessage);
    }

    // Retrieve conversation history from PostgreSQL
    public List<String> getConversationHistory(
            String conversationId) {

        List<ConversationMessage> messages =
                repository.findByConversationIdOrderByCreatedAtAsc(
                        conversationId
                );

        List<String> history = new ArrayList<>();

        for (ConversationMessage message : messages) {

            if ("CUSTOMER".equals(message.getRole())) {
                history.add("Customer: " + message.getContent());
            } else {
                history.add("SupportIQ AI: " + message.getContent());
            }
        }

        return history;
    }

    // Clear conversation history from PostgreSQL
    @Transactional
    public void clearConversation(String conversationId) {

        repository.deleteByConversationId(conversationId);
    }
}
