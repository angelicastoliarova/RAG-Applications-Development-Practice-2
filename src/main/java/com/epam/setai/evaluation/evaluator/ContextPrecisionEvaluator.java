package com.epam.setai.evaluation.evaluator;

import com.epam.setai.evaluation.EvaluationSample;
import com.epam.setai.evaluation.EvaluationScore;
import com.epam.setai.evaluation.LlmClient;

public class ContextPrecisionEvaluator extends BaseEvaluator {
    public ContextPrecisionEvaluator(LlmClient llmClient) {
        super("context_precision", llmClient);
    }

    @Override
    public EvaluationScore evaluate(EvaluationSample sample) {
        EvaluationScore external = llmClient.judge(name, sample);
        if (external.score() > 0.0) return external;

        double score = Math.min(1.0, overlapScore(sample.reference(), sample.getContextAsString()) + 0.3);
        return score(score, "Context precision checks whether retrieved context is useful for the reference answer.");
    }
}
