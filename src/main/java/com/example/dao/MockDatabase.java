package com.example.dao;

import com.example.model.EvaluationMetric;
import com.example.model.MachineLearningModel;
import com.example.model.MLWorkspace;
import java.util.ArrayList;
import java.util.List;

public class MockDatabase {

    // In-memory data stores, shared across all resource classes
    public static final List<MLWorkspace> WORKSPACES = new ArrayList<>();
    public static final List<MachineLearningModel> MODELS = new ArrayList<>();
    public static final List<EvaluationMetric> METRICS = new ArrayList<>();

    // Pre-populate with sample data
    static {
        // Sample workspaces
        MLWorkspace ws1 = new MLWorkspace("WS-VISION-01", "Computer Vision Lab", 500);
        MLWorkspace ws2 = new MLWorkspace("WS-NLP-02", "NLP Research Team", 300);
        WORKSPACES.add(ws1);
        WORKSPACES.add(ws2);

        // Sample models
        MachineLearningModel m1 = new MachineLearningModel("MOD-8832", "TensorFlow", "DEPLOYED", 0.91, "WS-VISION-01");
        MachineLearningModel m2 = new MachineLearningModel("MOD-9910", "PyTorch", "TRAINING", 0.76, "WS-NLP-02");
        MachineLearningModel m3 = new MachineLearningModel("MOD-1123", "Scikit-Learn", "DEPRECATED", 0.65, "WS-VISION-01");
        MODELS.add(m1);
        MODELS.add(m2);
        MODELS.add(m3);

        // Link models to workspaces
        ws1.getModelIds().add("MOD-8832");
        ws1.getModelIds().add("MOD-1123");
        ws2.getModelIds().add("MOD-9910");

        // Sample metrics
        METRICS.add(new EvaluationMetric(0.91, "MOD-8832"));
        METRICS.add(new EvaluationMetric(0.76, "MOD-9910"));
    }
}