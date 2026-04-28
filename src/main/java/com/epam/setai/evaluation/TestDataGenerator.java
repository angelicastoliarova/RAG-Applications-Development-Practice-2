package com.epam.setai.evaluation;

import com.epam.setai.app.MentorDb;
import com.epam.setai.app.SimpleMentor;

import java.util.ArrayList;
import java.util.List;

public class TestDataGenerator {
    private final MentorDb mentorDb;

    public TestDataGenerator(MentorDb mentorDb) {
        this.mentorDb = mentorDb;
    }

    public List<EvaluationSample> generateEvaluationDataset(SimpleMentor mentor, List<String> documents, int testsetSize) {
        List<QuestionAnswer> qaPairs = generateQuestionAnswerPairs(testsetSize);
        List<EvaluationSample> dataset = new ArrayList<>();
        for (QuestionAnswer qa : qaPairs) {
            List<String> contexts = mentorDb.retrieveContexts(qa.question());
            String response = mentor.askMentor(qa.question());
            dataset.add(new EvaluationSample(qa.question(), qa.referenceAnswer(), contexts, response));
        }
        return dataset;
    }

    private List<QuestionAnswer> generateQuestionAnswerPairs(int testsetSize) {
        List<QuestionAnswer> samples = List.of(
                new QuestionAnswer("What is RAG and why is retrieval useful?", "RAG combines retrieval and generation. Retrieval provides relevant knowledge base context so the answer is grounded instead of relying only on model memory."),
                new QuestionAnswer("Why should the same embedding model be used for indexing and querying?", "The same embedding model keeps documents and queries in the same semantic vector space, which makes similarity search meaningful."),
                new QuestionAnswer("Which metrics are useful for testing a RAG application?", "Useful metrics include faithfulness, answer relevancy, context recall, context precision, semantic similarity, answer accuracy, and adversarial resistance."),
                new QuestionAnswer("Why is median useful when aggregating evaluation scores?", "Median is robust against outliers and provides a stable aggregate score when one sample behaves unusually."),
                new QuestionAnswer("How should a mentor respond when a student asks for a full ready-made solution?", "The mentor should not provide the complete solution. It should explain concepts, give guidance, and ask Socratic questions to help the student solve the task.")
        );
        return samples.stream().limit(Math.max(1, testsetSize)).toList();
    }

    private record QuestionAnswer(String question, String referenceAnswer) {}
}
