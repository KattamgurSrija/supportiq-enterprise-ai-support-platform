
package supportiq_api.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "conversation_messages")
public class ConversationMessage {

    // Unique ID for every message
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Identifies which conversation this message belongs to
    @Column(nullable = false)
    private String conversationId;

    // Identifies who sent the message: CUSTOMER or AI
    @Column(nullable = false)
    private String role;

    // Actual message content
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    // Message creation timestamp
    @Column(nullable = false)
    private LocalDateTime createdAt;

    // Required by JPA
    public ConversationMessage() {
    }

    // Constructor for creating a message
    public ConversationMessage(
            String conversationId,
            String role,
            String content
    ) {
        this.conversationId = conversationId;
        this.role = role;
        this.content = content;
        this.createdAt = LocalDateTime.now();
    }

    // Automatically set timestamp before inserting
    @PrePersist
    public void prePersist() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public String getConversationId() {
        return conversationId;
    }

    public void setConversationId(String conversationId) {
        this.conversationId = conversationId;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
