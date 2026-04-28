# Module 2 Part 2 — RAG Applications Testing (Java)

This project implements a comprehensive JUnit 5 test suite for evaluating a `SimpleMentor` RAG application using LLM-as-a-judge style evaluators.

## Implemented Components

- `SimpleMentor`
- `MentorDb`
- `documents/` knowledge base markdown files
- `LlmClient`
- `EvaluationSample`
- `EvaluationScore`
- `TestDataGenerator`
- `TestDatasetManager`
- `Statistics`

## Evaluators

- `FaithfulnessEvaluator`
- `AnswerRelevancyEvaluator`
- `ContextRecallEvaluator`
- `ContextPrecisionEvaluator`
- `SemanticSimilarityEvaluator`
- `AnswerAccuracyEvaluator`
- `AdversarialEvaluator`

## Test Suite

- `@BeforeAll` setup
- dataset generation and JSON caching
- minimum 5 evaluation samples
- median-based assertions
- adversarial prompt-injection test

## Run

```bash
mvn clean test
```

Generate report:

```bash
mvn surefire-report:report
```

## Configuration

Use `.env.example` as a template.

Default stable local mode:

```env
MOCK_LLM=true
TESTSET_SIZE=5
RETRIEVER_MAX_RESULTS=3
RETRIEVER_SIMILARITY_THRESHOLD=0.50
```

Optional DIAL mode:

```env
MOCK_LLM=false
API_DEPLOYMENT_NAME=gpt-5-mini-2025-08-07
API_BASE_URL=https://ai-proxy.lab.epam.com
API_KEY=your_api_key_here
```

## Notes

The project is runnable locally without secrets. `LlmClient` includes an optional DIAL HTTP path, while evaluators use deterministic fallback logic in mock mode to avoid runtime dependency failures.
