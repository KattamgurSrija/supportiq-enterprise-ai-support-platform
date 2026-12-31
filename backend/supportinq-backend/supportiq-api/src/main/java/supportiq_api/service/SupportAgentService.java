
package supportiq_api.service;

import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import supportiq_api.knowledge.KnowledgeBaseService;

import java.util.List;

@Service
public class SupportAgentService {

    private static final Logger logger =
            LoggerFactory.getLogger(SupportAgentService.class);

    private final AIService aiService;
    private final KnowledgeBaseService knowledgeBaseService;
    private final ConversationMemoryService conversationMemoryService;

    // Maximum number of previous messages included in AI context
    private static final int MAX_CONTEXT_MESSAGES = 6;

    // Constructor injection
    public SupportAgentService(
            AIService aiService,
            KnowledgeBaseService knowledgeBaseService,
            ConversationMemoryService conversationMemoryService) {

        this.aiService = aiService;
        this.knowledgeBaseService = knowledgeBaseService;
        this.conversationMemoryService = conversationMemoryService;
    }

    // Main AI agent workflow
    public String processCustomerIssue(String customerIssue) {

        logger.info("SupportIQ AI Agent started");

        // Step 1: Validate customer issue
        if (customerIssue == null || customerIssue.isBlank()) {

            logger.warn("Customer issue is empty");

            return aiService.getSupportSuggestion(
                    "Customer did not provide an issue."
            );
        }

        // Step 2: Identify issue category
        String issueCategory =
                identifyIssueCategory(customerIssue);

        logger.info("Detected issue category: {}", issueCategory);

        // Day 44: Explain why the issue was classified
        String classificationReason =
                explainIssueCategory(customerIssue, issueCategory);

        logger.info(
                "Agent Decision: Issue Category = {}, Reason = {}",
                issueCategory,
                classificationReason
        );

        // Step 3: Agent selects a knowledge tool
        String knowledge = selectKnowledgeTool(issueCategory);

        logger.info(
                "Agent selected knowledge tool for category: {}",
                issueCategory
        );

        // Day 44: Explain the knowledge tool selection
        logger.info(
                "Agent Decision: Knowledge Tool = {}, Reason = {}",
                issueCategory,
                "Selected the knowledge source matching the detected issue category"
        );

        // Step 4: Enrich issue with relevant support knowledge
        String enrichedIssue = """
                CUSTOMER ISSUE:
                %s

                ISSUE CATEGORY:
                %s

                RELEVANT SUPPORT KNOWLEDGE:
                %s

                Use the relevant support knowledge to generate
                a safe and helpful troubleshooting response.
                """.formatted(customerIssue, issueCategory, knowledge);

        // Step 5: Send information to AI service
        String aiResponse =
                aiService.getSupportSuggestion(enrichedIssue);

        logger.info("SupportIQ AI Agent completed");

        // Step 6: Return AI response
        return aiResponse;
    }

    // Day 41 and Day 42: Process issue using conversation memory
    // Day 43: Optimize conversation context
    // Day 44: Add agent decision logging
    public String processConversation(
            String conversationId,
            String customerIssue) {

        logger.info("Conversation started: {}", conversationId);

        // Step 1: Validate conversation ID
        if (conversationId == null || conversationId.isBlank()) {

            throw new IllegalArgumentException(
                    "Conversation ID cannot be empty"
            );
        }

        // Step 2: Validate customer issue
        if (customerIssue == null || customerIssue.isBlank()) {

            throw new IllegalArgumentException(
                    "Customer issue cannot be empty"
            );
        }

        // Step 3: Save current customer message in PostgreSQL
        conversationMemoryService.saveCustomerMessage(
                conversationId,
                customerIssue
        );

        // Step 4: Retrieve conversation history
        List<String> history =
                conversationMemoryService.getConversationHistory(
                        conversationId
                );

        // Step 5: Exclude the current customer message
        int historyEnd = Math.max(0, history.size() - 1);

        // Step 6: Select only the latest previous messages
        int historyStart = Math.max(
                0,
                historyEnd - MAX_CONTEXT_MESSAGES
        );

        List<String> recentHistory =
                history.subList(historyStart, historyEnd);

        logger.info(
                "Conversation context optimized. Total history: {}, Messages used: {}",
                history.size(),
                recentHistory.size()
        );

        // Step 7: Build optimized AI context
        String previousContext;

        if (recentHistory.isEmpty()) {

            previousContext = "No previous conversation messages.";

        } else {

            previousContext = String.join(
                    "\n",
                    recentHistory
            );
        }

        String contextualIssue = """
                PREVIOUS CONVERSATION CONTEXT:
                %s

                CURRENT CUSTOMER ISSUE:
                %s

                Instructions:
                Use the recent conversation context to understand
                the customer's situation.

                Focus on the current customer issue.
                Avoid repeating troubleshooting steps that were
                already attempted when possible.

                Provide a relevant, safe, and helpful response.
                """.formatted(
                previousContext,
                customerIssue
        );

        // Step 8: Process through the existing AI agent workflow
        String aiResponse =
                processCustomerIssue(contextualIssue);

        // Step 9: Save AI response in PostgreSQL
        conversationMemoryService.saveAIResponse(
                conversationId,
                aiResponse
        );

        logger.info("Conversation completed: {}", conversationId);

        // Step 10: Return AI response
        return aiResponse;
    }

    // Issue classification
    private String identifyIssueCategory(String customerIssue) {

        String issue = customerIssue.toLowerCase();

        if (issue.contains("login")
                || issue.contains("password")
                || issue.contains("sign in")) {

            return "LOGIN";
        }

        if (issue.contains("payment")
                || issue.contains("billing")
                || issue.contains("charge")) {

            return "PAYMENT";
        }

        if (issue.contains("network")
                || issue.contains("internet")
                || issue.contains("connection")) {

            return "NETWORK";
        }

        return "GENERAL";
    }

    // Day 44: Explain why the agent classified the issue
    private String explainIssueCategory(
            String customerIssue,
            String issueCategory) {

        String issue = customerIssue.toLowerCase();

        switch (issueCategory) {

            case "LOGIN":
                return "Customer issue contains login, password, or sign-in keywords";

            case "PAYMENT":
                return "Customer issue contains payment, billing, or charge keywords";

            case "NETWORK":
                return "Customer issue contains network, internet, or connection keywords";

            default:
                return "No specific category keywords matched, so GENERAL was selected";
        }
    }

    // Agent tool selection
    private String selectKnowledgeTool(String issueCategory) {

        // Retrieve knowledge documents
        List<String> documents =
                knowledgeBaseService.getAllKnowledgeDocuments();

        // LOGIN tool
        if (issueCategory.equals("LOGIN")) {

            logger.info("Login Knowledge Tool selected");

            return findDocumentByKeyword(documents, "Login");
        }

        // PAYMENT tool
        if (issueCategory.equals("PAYMENT")) {

            logger.info("Payment Knowledge Tool selected");

            return findDocumentByKeyword(documents, "Payment");
        }

        // NETWORK tool
        if (issueCategory.equals("NETWORK")) {

            logger.info("Network Knowledge Tool selected");

            return findDocumentByKeyword(documents, "Network");
        }

        // GENERAL tool
        logger.info("General Knowledge Tool selected");

        return String.join("\n\n", documents);
    }

    // Search knowledge documents by category keyword
    private String findDocumentByKeyword(
            List<String> documents,
            String keyword) {

        for (String document : documents) {

            if (document.toLowerCase().contains(
                    keyword.toLowerCase())) {

                return document;
            }
        }

        // If no matching document is found, use all knowledge
        return String.join("\n\n", documents);
    }
}
