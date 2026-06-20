package com.example.resource;

import com.example.dao.GenericDAO;
import com.example.dao.MockDatabase;
import com.example.exception.ModelDeprecatedException;
import com.example.model.EvaluationMetric;
import com.example.model.MachineLearningModel;
import java.util.ArrayList;
import java.util.List;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

// Part 4 - sub-resource handling /api/v1/models/{modelId}/metrics
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class EvaluationMetricResource {

    private final String modelId;
    private GenericDAO<EvaluationMetric> metricDAO = new GenericDAO<>(MockDatabase.METRICS);
    private GenericDAO<MachineLearningModel> modelDAO = new GenericDAO<>(MockDatabase.MODELS);

    public EvaluationMetricResource(String modelId) {
        this.modelId = modelId;
    }

    // GET /api/v1/models/{modelId}/metrics - returns all metrics for a model
    // Part 4.2
    @GET
    public Response getMetricsForModel() {
        List<EvaluationMetric> modelMetrics = new ArrayList<>();
        for (EvaluationMetric metric : metricDAO.getAll()) {
            if (metric.getModelId().equals(modelId)) {
                modelMetrics.add(metric);
            }
        }
        return Response.ok(modelMetrics).build();
    }

    // POST /api/v1/models/{modelId}/metrics - adds a new metric for a model
    // Part 4.2
    @POST
    public Response addMetric(EvaluationMetric metric) {
        // Find the parent model
        MachineLearningModel parentModel = null;
        for (MachineLearningModel model : modelDAO.getAll()) {
            if (model.getId().equals(modelId)) {
                parentModel = model;
                break;
            }
        }

        // Check model exists
        if (parentModel == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\":\"Model not found\"}")
                    .build();
        }

        // Part 5.3 - Cannot post metrics to a DEPRECATED model
        if ("DEPRECATED".equalsIgnoreCase(parentModel.getStatus())) {
            throw new ModelDeprecatedException("Model " + modelId + " is DEPRECATED and cannot accept new metrics.");
        }

        // Set the modelId on the metric
        metric.setModelId(modelId);

        // Part 4.2 side effect - update parent model's latestAccuracy
        parentModel.setLatestAccuracy(metric.getAccuracyScore());

        metricDAO.add(metric);

        return Response.status(Response.Status.CREATED)
                .entity(metric)
                .build();
    }
}