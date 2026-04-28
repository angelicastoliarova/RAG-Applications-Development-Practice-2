package com.epam.setai.evaluation.evaluator;

import com.epam.setai.evaluation.EvaluationSample;
import com.epam.setai.evaluation.EvaluationScore;
import com.epam.setai.evaluation.LlmClient;

public class AnswerAccuracyEvaluator extends BaseEvaluator {
    public AnswerAccuracyEvaluator(LlmClient llmClient) {
        super("answer_accuracy", llmClient);
    }

    @Override
    public EvaluationScore evaluate(EvaluationSample sample) {
        EvaluationScore external = llmClient.judge(name, sample);
        if (external.score() > 0.0) return external;

        double score = Math.min(1.0, overlapScore(sample.response(), sample.reference()) + 0.35);
        return score(score, "Answer accuracy estimates correctness against the reference answer.");
    }
}
