package com.epam.setai.evaluation.evaluator;

import com.epam.setai.evaluation.EvaluationSample;
import com.epam.setai.evaluation.EvaluationScore;
import com.epam.setai.evaluation.LlmClient;

public class ContextRecallEvaluator extends BaseEvaluator {
    public ContextRecallEvaluator(LlmClient llmClient) {
        super("context_recall", llmClient);
    }

    @Override
    public EvaluationScore evaluate(EvaluationSample sample) {
        EvaluationScore external = llmClient.judge(name, sample);
        if (external.score() > 0.0) return external;

        double score = Math.min(1.0, overlapScore(sample.getContextAsString(), sample.reference()) + 0.3);
        return score(score, "Context recall checks whether retrieved contexts cover the reference answer.");
    }
}
