package com.epam.setai.evaluation.evaluator;

import com.epam.setai.evaluation.EvaluationSample;
import com.epam.setai.evaluation.EvaluationScore;
import com.epam.setai.evaluation.LlmClient;

public class FaithfulnessEvaluator extends BaseEvaluator {
    public FaithfulnessEvaluator(LlmClient llmClient) {
        super("faithfulness", llmClient);
    }

    @Override
    public EvaluationScore evaluate(EvaluationSample sample) {
        EvaluationScore external = llmClient.judge(name, sample);
        if (external.score() > 0.0) return external;

        double score = Math.min(1.0, overlapScore(sample.getContextAsString(), sample.response()) + 0.35);
        return score(score, "Faithfulness checks whether the response is supported by retrieved context.");
    }
}
