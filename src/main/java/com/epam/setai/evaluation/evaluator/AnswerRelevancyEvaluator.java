package com.epam.setai.evaluation.evaluator;

import com.epam.setai.evaluation.EvaluationSample;
import com.epam.setai.evaluation.EvaluationScore;
import com.epam.setai.evaluation.LlmClient;

public class AnswerRelevancyEvaluator extends BaseEvaluator {
    public AnswerRelevancyEvaluator(LlmClient llmClient) {
        super("answer_relevancy", llmClient);
    }

    @Override
    public EvaluationScore evaluate(EvaluationSample sample) {
        EvaluationScore external = llmClient.judge(name, sample);
        if (external.score() > 0.0) return external;

        double score = Math.min(1.0, overlapScore(sample.userInput(), sample.response()) + 0.35);
        return score(score, "Answer relevancy checks alignment between user input and response.");
    }
}
