
package supportiq_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import supportiq_api.entity.ConversationMessage;

import java.util.List;

@Repository
public interface ConversationMessageRepository
        extends JpaRepository<ConversationMessage, Long> {

    // Retrieve all messages for a conversation
    List<ConversationMessage> findByConversationIdOrderByCreatedAtAsc(
            String conversationId
    );

    // Delete all messages belonging to a conversation
    void deleteByConversationId(String conversationId);
}
