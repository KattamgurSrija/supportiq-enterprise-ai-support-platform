
package supportiq_api.service;

import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.client.RestClient;
import org.springframework.http.client.JdkClientHttpRequestFactory;

import supportiq_api.knowledge.KnowledgeBaseService;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;
import java.util.Map;

@Service
public class AIService {

    private static final Logger logger =
            LoggerFactory.getLogger(AIService.class);

    private final ObjectMapper objectMapper = new ObjectMapper();

    private final KnowledgeBaseService knowledgeBaseService;

    // Constructor injection
    public AIService(KnowledgeBaseService knowledgeBaseService) {
        this.knowledgeBaseService = knowledgeBaseService;
    }

    // Configure HTTP client connection timeout
    private static final HttpClient httpClient =
            HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(30))
                    .build();

    // Configure request timeout
    private static JdkClientHttpRequestFactory createRequestFactory() {

        JdkClientHttpRequestFactory factory =
                new JdkClientHttpRequestFactory(httpClient);

        factory.setReadTimeout(Duration.ofMinutes(5));

        return factory;
    }

    // Connect to local Ollama server
    private final RestClient restClient =
            RestClient.builder()
                    .baseUrl("http://localhost:11434")
                    .requestFactory(createRequestFactory())
                    .build();

    // Generate AI support suggestions
    public String getSupportSuggestion(String ticketIssue) {

        logger.info("Sending customer issue to Ollama AI");

        // Load knowledge documents
        List<String> documents =
                knowledgeBaseService.getAllKnowledgeDocuments();

        // Combine knowledge documents
        String knowledgeContext = String.join(
                "\n\n",
                documents
        );

        logger.info(
                "Knowledge documents added to AI prompt: {}",
                documents.size()
        );

        // Shorter prompt to reduce unnecessary AI output
        String prompt = """
                You are SupportIQ, a professional customer support assistant.

                Analyze the customer issue using the provided knowledge documents.

                CUSTOMER ISSUE:
                %s

                KNOWLEDGE DOCUMENTS:
                %s

                RULES:
                - Use simple, polite, professional English.
                - Provide exactly three practical troubleshooting steps.
                - Use relevant knowledge documents when applicable.
                - Do not invent information or contact details.
                - Never request passwords or sensitive information.
                - Never claim to access or change customer accounts.
                - Recommend official password reset procedures for login issues.
                - Do not include unrelated knowledge.
                - Keep the response concise.

                Return only a JSON object with exactly these fields:
                {
                  "problemSummary": "Brief explanation of the issue",
                  "troubleshootingSteps": [
                    "First step",
                    "Second step",
                    "Third step"
                  ],
                  "closingMessage": "Polite closing message"
                }
                """.formatted(ticketIssue, knowledgeContext);

        // Prepare Ollama request
        Map<String, Object> request = Map.of(
                "model", "llama3.2",

                "messages", List.of(
                        Map.of(
                                "role", "user",
                                "content", prompt
                        )
                ),

                // Ask Ollama to generate JSON output
                "format", "json",

                "options", Map.of(
                        "temperature", 0.2,
                        "num_predict", 1000
                ),

                "stream", false
        );

        try {

            logger.info("Calling Ollama API");

            // Send request to Ollama
            Map response = restClient.post()
                    .uri("/api/chat")
                    .body(request)
                    .retrieve()
                    .body(Map.class);

            // Check response
            if (response == null) {

                logger.error("Ollama returned an empty response");

                return createFallbackResponse();
            }

            // Extract message
            Object messageObject = response.get("message");

            if (!(messageObject instanceof Map<?, ?> message)) {

                logger.error("Ollama response did not contain a message");

                return createFallbackResponse();
            }

            // Extract AI content
            Object contentObject = message.get("content");

            if (!(contentObject instanceof String aiResponse)
                    || aiResponse.isBlank()) {

                logger.error("Ollama returned empty AI content");

                return createFallbackResponse();
            }

            // Log completion information to help diagnose truncation
            logger.info(
                    "Ollama response received. Response length: {}",
                    aiResponse.length()
            );

            logger.info(
                    "Ollama completion reason: {}",
                    response.get("done_reason")
            );

            logger.info("Validating AI JSON response");

            // Validate and format response
            return validateAndFormatResponse(aiResponse);

        } catch (Exception e) {

            logger.error(
                    "Error while communicating with Ollama: {}",
                    e.getMessage()
            );

            return createFallbackResponse();
        }
    }

    // Validate JSON generated by AI
    private String validateAndFormatResponse(String aiResponse) {

        try {

            // Remove optional Markdown code fences
            String cleanedResponse = aiResponse.trim()
                    .replaceFirst("^```(?:json)?\\s*", "")
                    .replaceFirst("\\s*```$", "");

            // Parse JSON
            JsonNode root = objectMapper.readTree(cleanedResponse);

            // Extract required fields
            JsonNode summary = root.get("problemSummary");
            JsonNode steps = root.get("troubleshootingSteps");
            JsonNode closing = root.get("closingMessage");

            // Validate summary and closing message
            if (summary == null || !summary.isTextual()
                    || summary.asText().isBlank()
                    || closing == null || !closing.isTextual()
                    || closing.asText().isBlank()) {

                logger.warn("AI response is missing required text fields");

                return createFallbackResponse();
            }

            // Validate exactly three troubleshooting steps
            if (steps == null || !steps.isArray() || steps.size() != 3) {

                logger.warn("AI response must contain exactly three steps");

                return createFallbackResponse();
            }

            // Build clean JSON response
            ObjectNode validatedResponse =
                    objectMapper.createObjectNode();

            validatedResponse.put(
                    "problemSummary",
                    summary.asText()
            );

            ArrayNode validatedSteps =
                    objectMapper.createArrayNode();

            // Validate each troubleshooting step
            for (JsonNode step : steps) {

                if (!step.isTextual() || step.asText().isBlank()) {

                    logger.warn("AI response contains an invalid step");

                    return createFallbackResponse();
                }

                validatedSteps.add(step.asText());
            }

            validatedResponse.set(
                    "troubleshootingSteps",
                    validatedSteps
            );

            validatedResponse.put(
                    "closingMessage",
                    closing.asText()
            );

            logger.info("AI JSON response validated successfully");

            // Return clean JSON
            return objectMapper.writeValueAsString(validatedResponse);

        } catch (Exception e) {

            logger.error(
                    "AI JSON validation failed: {}",
                    e.getMessage()
            );

            return createFallbackResponse();
        }
    }

    // Return structured fallback response
    private String createFallbackResponse() {

        ObjectNode fallback = objectMapper.createObjectNode();

        fallback.put(
                "problemSummary",
                "We could not generate a support suggestion right now."
        );

        ArrayNode steps = objectMapper.createArrayNode();

        steps.add("Please check the information you entered.");
        steps.add("Please try again in a few moments.");
        steps.add("If the problem continues, contact your official support team.");

        fallback.set("troubleshootingSteps", steps);

        fallback.put(
                "closingMessage",
                "We apologize for the inconvenience. Please try again later."
        );

        try {

            return objectMapper.writeValueAsString(fallback);

        } catch (Exception e) {

            return "{\"problemSummary\":\"AI service unavailable\","
                    + "\"troubleshootingSteps\":["
                    + "\"Please try again later.\","
                    + "\"Check your connection.\","
                    + "\"Contact your official support team.\"],"
                    + "\"closingMessage\":\"Please try again later.\"}";
        }
    }
}
