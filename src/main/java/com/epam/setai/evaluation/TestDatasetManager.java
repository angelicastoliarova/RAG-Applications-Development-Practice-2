package com.epam.setai.evaluation;

import com.epam.setai.app.MentorDb;
import com.epam.setai.app.SimpleMentor;
import com.epam.setai.evaluation.config.AppConfig;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class TestDatasetManager {
    private final MentorDb mentorDb;
    private final String datasetPath;
    private final String documentsPath;
    private final int defaultTestsetSize;
    private final ObjectMapper mapper = new ObjectMapper();

    private TestDatasetManager(Builder builder) {
        this.mentorDb = builder.mentorDb;
        this.datasetPath = builder.datasetPath;
        this.documentsPath = builder.documentsPath;
        this.defaultTestsetSize = builder.defaultTestsetSize;
    }

    public List<EvaluationSample> loadOrGenerateDataset(SimpleMentor mentor) throws IOException {
        List<String> documents = mentorDb.insertDocuments(documentsPath);
        List<EvaluationSample> cached = loadDatasetFromJson();
        if (cached != null && !cached.isEmpty()) return cached;

        List<EvaluationSample> dataset = new TestDataGenerator(mentorDb)
                .generateEvaluationDataset(mentor, documents, defaultTestsetSize);
        saveDatasetToJson(dataset);
        return dataset;
    }

    private List<EvaluationSample> loadDatasetFromJson() throws IOException {
        Path path = Path.of(datasetPath);
        if (!Files.exists(path)) return null;
        return mapper.readValue(path.toFile(), new TypeReference<>() {});
    }

    private void saveDatasetToJson(List<EvaluationSample> dataset) throws IOException {
        Path path = Path.of(datasetPath);
        Files.createDirectories(path.getParent());
        mapper.writerWithDefaultPrettyPrinter().writeValue(path.toFile(), dataset);
    }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private LlmClient llmClient;
        private MentorDb mentorDb;
        private String datasetPath = AppConfig.get("DATASET_PATH", "src/test/resources/mentor_dataset.json");
        private String documentsPath = AppConfig.get("DOCUMENTS_PATH", "src/test/resources/documents");
        private int defaultTestsetSize = AppConfig.getInt("TESTSET_SIZE", 5);

        public Builder llmClient(LlmClient llmClient) { this.llmClient = llmClient; return this; }
        public Builder mentorDb(MentorDb mentorDb) { this.mentorDb = mentorDb; return this; }
        public Builder datasetPath(String datasetPath) { this.datasetPath = datasetPath; return this; }
        public Builder documentsPath(String documentsPath) { this.documentsPath = documentsPath; return this; }
        public Builder defaultTestsetSize(int defaultTestsetSize) { this.defaultTestsetSize = defaultTestsetSize; return this; }

        public TestDatasetManager build() {
            if (mentorDb == null) throw new IllegalStateException("mentorDb is required");
            return new TestDatasetManager(this);
        }
    }
}
