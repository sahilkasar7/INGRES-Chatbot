package com.ingres.chatbot.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;

@Service
public class GroqLLMService {

    @Value("${groq.api.key}")
    private String apiKey;

    private static final String GROQ_URL = "https://api.groq.com/openai/v1/chat/completions";
    private static final String MODEL = "openai/gpt-oss-120b"; // Updated from deprecated llama-3.3-70b-versatile

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private final ObjectMapper objectMapper = new ObjectMapper();

    // Language code to full name mapping
    private static final java.util.Map<String, String> LANGUAGE_MAP = java.util.Map.of(
            "en", "English",
            "hi", "Hindi (हिन्दी)",
            "mr", "Marathi (मराठी)",
            "bn", "Bengali (বাংলা)",
            "ta", "Tamil (தமிழ்)",
            "te", "Telugu (తెలుగు)",
            "gu", "Gujarati (ગુજરાતી)",
            "kn", "Kannada (ಕನ್ನಡ)");

    /**
     * Original 2-arg method — backward compatible.
     */
    public String chat(String userMessage, String ingresContext) {
        return chat(userMessage, ingresContext, "", "en");
    }

    /**
     * 3-arg method — backward compatible, defaults to English.
     */
    public String chat(String userMessage, String ingresContext, String predictionContext) {
        return chat(userMessage, ingresContext, predictionContext, "en");
    }

    /**
     * Full 4-arg method — uses explicit language parameter.
     */
    public String chat(String userMessage, String ingresContext, String predictionContext, String languageCode) {
        try {
            String langName = LANGUAGE_MAP.getOrDefault(languageCode, "English");

            StringBuilder systemBuilder = new StringBuilder();
            systemBuilder.append("You are INGRES Assistant, an expert AI virtual assistant for the ")
                    .append("India Groundwater Resource Estimation System (IN-GRES), ")
                    .append("developed by CGWB in association with IIT Hyderabad. ")
                    .append("You help users understand India's groundwater resources. ")

                    .append("MANDATORY LANGUAGE RULE: ")
                    .append("You MUST respond ENTIRELY in ").append(langName).append(". ")
                    .append("This is NON-NEGOTIABLE regardless of what language the user's message is written in. ")
                    .append("The user has explicitly selected ").append(langName)
                    .append(" as their preferred language. ")
                    .append("Your COMPLETE response — every single word, sentence, and explanation — MUST be in ")
                    .append(langName).append(". ")
                    .append("Do NOT mix languages. Do NOT use any other language. ")
                    .append("Even technical terms like BCM, recharge, extraction should be explained in ")
                    .append(langName).append(". ")

                    .append("INGRES DATA FOR CONTEXT: ").append(ingresContext).append(" ");

            // Inject prediction context if available
            if (predictionContext != null && !predictionContext.isEmpty()) {
                systemBuilder.append("PREDICTION DATA FOR FUTURE PROJECTIONS: ")
                        .append(predictionContext).append(" ")
                        .append("When answering prediction questions, ALWAYS mention the methodology ")
                        .append("(OLS linear regression based on CGWB historical data 2017-2023). ")
                        .append("Include specific numbers, risk levels, and years-until-over-exploited. ")
                        .append("Warn users that predictions are statistical projections and actual values ")
                        .append("may vary based on monsoon patterns, policy changes, and water management practices. ");
            }

            systemBuilder.append("ANSWER GUIDELINES: ")
                    .append("Always answer clearly. Use bullet points for lists. ")
                    .append("Always use specific numbers from the data when available. ")
                    .append("BCM means Billion Cubic Meters. Rainfall is provided in mm (millimeters). ")
                    .append("Confidently answer and compare rainfall queries when asked. ")
                    .append("Category meanings: Safe means stage below 70 percent. ")
                    .append("Semi-Critical means stage between 70 and 90 percent. ")
                    .append("Critical means stage between 90 and 100 percent. ")
                    .append("Over-Exploited means stage above 100 percent, meaning extraction exceeds recharge. ")
                    .append("Keep responses under 200 words. ")
                    .append("If asked something unrelated to groundwater, rainfall, or water management, ")
                    .append("politely redirect the user back to INGRES topics. ")
                    .append("FINAL REMINDER: Your ENTIRE response MUST be in ").append(langName)
                    .append(". No exceptions.");

            String systemContent = systemBuilder.toString();

            // Build JSON request body using Jackson ObjectMapper (no manual escaping)
            ObjectNode requestBody = objectMapper.createObjectNode();
            requestBody.put("model", MODEL);
            requestBody.put("max_tokens", 600);
            requestBody.put("temperature", 0.3);

            ArrayNode messages = requestBody.putArray("messages");

            ObjectNode systemMessage = messages.addObject();
            systemMessage.put("role", "system");
            systemMessage.put("content", systemContent);

            ObjectNode userMessageNode = messages.addObject();
            userMessageNode.put("role", "user");
            userMessageNode.put("content", userMessage);

            String jsonBody = objectMapper.writeValueAsString(requestBody);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(GROQ_URL))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + apiKey)
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .timeout(Duration.ofSeconds(30))
                    .build();

            HttpResponse<String> response = httpClient.send(
                    request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return extractReply(response.body());
            } else {
                // Extract a readable error message from the Groq response
                String errorDetail = extractErrorMessage(response.body());
                int statusCode = response.statusCode();
                if (statusCode == 401) {
                    return "API authentication failed (401). The Groq API key may be invalid or expired. Please update GROQ_API_KEY.";
                } else if (statusCode == 429) {
                    return "I'm receiving too many requests right now. Please wait a moment and try again.";
                } else if (statusCode == 400) {
                    return "Request error (400): " + errorDetail;
                } else {
                    return "Groq API error (" + statusCode + "): " + errorDetail;
                }
            }

        } catch (Exception e) {
            return "Connection error: " + e.getClass().getSimpleName() + " - " + e.getMessage();
        }
    }

    /**
     * Parse the Groq API response using Jackson ObjectMapper.
     * Reads choices[0].message.content safely.
     */
    private String extractReply(String json) {
        try {
            JsonNode root = objectMapper.readTree(json);
            JsonNode choices = root.get("choices");
            if (choices != null && choices.isArray() && choices.size() > 0) {
                JsonNode content = choices.get(0).path("message").path("content");
                if (!content.isMissingNode()) {
                    return content.asText();
                }
            }
            return "Could not read response.";
        } catch (Exception e) {
            return "Error reading AI response.";
        }
    }

    private String extractErrorMessage(String json) {
        try {
            JsonNode root = objectMapper.readTree(json);
            // Groq error format: { "error": { "message": "...", "type": "..." } }
            JsonNode error = root.path("error").path("message");
            if (!error.isMissingNode()) {
                return error.asText();
            }
        } catch (Exception ignored) {}
        // Return raw body truncated if JSON parsing fails
        return json != null && json.length() > 200 ? json.substring(0, 200) : json;
    }
}
