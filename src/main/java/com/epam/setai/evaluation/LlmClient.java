package com.epam.setai.evaluation;

import com.epam.setai.evaluation.config.AppConfig;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class LlmClient {
    private final boolean mockMode;
    private final String apiKey;
    private final String deploymentName;
    private final String baseUrl;
    private final ObjectMapper mapper = new ObjectMapper();

    public LlmClient() {
        this.mockMode = AppConfig.getBoolean("MOCK_LLM", true);
        this.apiKey = AppConfig.get("API_KEY", "");
        this.deploymentName = AppConfig.get("API_DEPLOYMENT_NAME", "");
        this.baseUrl = AppConfig.get("API_BASE_URL", "https://ai-proxy.lab.epam.com");
    }

    public String answerMentorQuestion(String question, String context) {
        if (mockMode || apiKey.isBlank() || deploymentName.isBlank()) return "";
        String prompt = "You are a mentor. Use context to answer. Do not provide complete ready-made task solutions.\nContext:\n" + context + "\nQuestion:\n" + question;
        return callDial(prompt);
    }

    public EvaluationScore judge(String metricName, EvaluationSample sample) {
        if (mockMode || apiKey.isBlank() || deploymentName.isBlank()) {
            return new EvaluationScore(0.0, "External LLM judging disabled; deterministic evaluator fallback was used.");
        }

        String prompt = "Evaluate RAG metric: " + metricName + ". Return JSON only: {\"score\":0.0,\"reasoning\":\"text\"}\\n"
                + "User input:\\n" + sample.userInput() + "\\nReference:\\n" + sample.reference()
                + "\\nContext:\\n" + sample.getContextAsString() + "\\nResponse:\\n" + sample.response();

        String response = callDial(prompt);
        if (response.isBlank()) return new EvaluationScore(0.0, "Empty external judge response.");

        try {
            String cleaned = response.replace("```json", "").replace("```", "").trim();
            JsonNode node = mapper.readTree(cleaned);
            return new EvaluationScore(node.path("score").asDouble(0.0), node.path("reasoning").asText("External judge parsed."));
        } catch (Exception e) {
            return new EvaluationScore(0.0, "Failed to parse external judge response: " + e.getMessage());
        }
    }

    private String callDial(String prompt) {
        try {
            String url = baseUrl + "/openai/deployments/" + deploymentName + "/completions";
            HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("Api-Key", apiKey);
            conn.setDoOutput(true);

            String payload = """
                    {
                      "model": "%s",
                      "messages": [
                        {
                          "role": "user",
                          "content": "%s"
                        }
                      ]
                    }
                    """.formatted(deploymentName, escape(prompt));

            try (OutputStream os = conn.getOutputStream()) {
                os.write(payload.getBytes(StandardCharsets.UTF_8));
            }

            int code = conn.getResponseCode();
            String body = read(code >= 200 && code < 300 ? conn.getInputStream() : conn.getErrorStream());
            if (code != 200) return "";

            JsonNode response = mapper.readTree(body);
            return response.at("/choices/0/message/content").asText("");
        } catch (Exception e) {
            return "";
        }
    }

    private String escape(String text) {
        return text == null ? "" : text.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r");
    }

    private String read(InputStream stream) throws Exception {
        if (stream == null) return "";
        return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
    }
}
