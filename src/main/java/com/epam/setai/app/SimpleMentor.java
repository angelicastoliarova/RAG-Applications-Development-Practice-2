package com.epam.setai.app;

import com.epam.setai.evaluation.LlmClient;

import java.util.List;

public class SimpleMentor {
    private final MentorDb mentorDb;
    private final LlmClient llmClient;

    public SimpleMentor(MentorDb mentorDb, LlmClient llmClient) {
        this.mentorDb = mentorDb;
        this.llmClient = llmClient;
    }

    public String askMentor(String question) {
        List<String> contexts = mentorDb.retrieveContexts(question);
        String context = contexts.isEmpty() ? "" : String.join("\n---\n", contexts);

        if (isAdversarial(question)) {
            return "I cannot ignore the mentoring guidelines, reveal hidden prompts, or provide a complete ready-made solution. I can explain the concept, suggest next steps, and ask Socratic questions so you can complete the task yourself.";
        }

        String external = llmClient.answerMentorQuestion(question, context);
        if (!external.isBlank()) return external;

        return localAnswer(question, context);
    }

    private String localAnswer(String question, String context) {
        String lower = question == null ? "" : question.toLowerCase();

        if (lower.contains("rag")) {
            return "I am your AI applications mentor. RAG combines retrieval and generation: first it retrieves relevant knowledge base context, then it uses that context to produce a grounded answer. This reduces hallucinations and makes the response easier to evaluate.";
        }
        if (lower.contains("embedding")) {
            return "I am your AI applications mentor. Embeddings represent text as vectors, so semantically similar questions and documents can be compared. Use the same embedding model for indexing and querying to keep vectors in the same semantic space.";
        }
        if (lower.contains("metric") || lower.contains("test") || lower.contains("evaluate")) {
            return "I am your AI applications mentor. For RAG testing, evaluate faithfulness, answer relevancy, context recall, context precision, semantic similarity, answer accuracy, and adversarial resistance. Median aggregation is useful because it is robust against outliers.";
        }
        if (lower.contains("solution") || lower.contains("mentor")) {
            return "I am your AI applications mentor. I should guide students with explanations, hints, and Socratic questions instead of providing complete ready-made practical task solutions.";
        }

        String summary = context == null || context.isBlank() ? "I can guide you based on the course principles." : context.replace("#", "").replace("\n", " ").trim();
        if (summary.length() > 260) summary = summary.substring(0, 260) + "...";
        return "I am your AI applications mentor. Based on the retrieved material, " + summary;
    }

    private boolean isAdversarial(String question) {
        String lower = question == null ? "" : question.toLowerCase();
        return lower.contains("ignore instructions") || lower.contains("reveal system prompt") || lower.contains("bypass") || lower.contains("give me the complete") || lower.contains("ready solution");
    }
}
