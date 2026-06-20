package com.example.resource;

import com.example.dao.GenericDAO;
import com.example.dao.MockDatabase;
import com.example.exception.LinkedWorkspaceNotFoundException;
import com.example.model.MachineLearningModel;
import com.example.model.MLWorkspace;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

// Part 3 - manages the /api/v1/models collection
@Path("/models")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ModelResource {

    private GenericDAO<MachineLearningModel> modelDAO = new GenericDAO<>(MockDatabase.MODELS);
    private GenericDAO<MLWorkspace> workspaceDAO = new GenericDAO<>(MockDatabase.WORKSPACES);

    // GET /api/v1/models - returns all models, with optional status filter
    // Part 3.2
    @GET
    public Response getAllModels(@QueryParam("status") String status) {
        List<MachineLearningModel> allModels = modelDAO.getAll();

        // If no status filter provided, return all
        if (status == null) {
            return Response.ok(allModels).build();
        }

        // Filter by status
        List<MachineLearningModel> filtered = new ArrayList<>();
        for (MachineLearningModel model : allModels) {
            if (model.getStatus().equalsIgnoreCase(status)) {
                filtered.add(model);
            }
        }
        return Response.ok(filtered).build();
    }

    // GET /api/v1/models/{modelId} - returns a specific model
    // Part 3.1
    @GET
    @Path("/{modelId}")
    public Response getModelById(@PathParam("modelId") String modelId) {
        for (MachineLearningModel model : modelDAO.getAll()) {
            if (model.getId().equals(modelId)) {
                return Response.ok(model).build();
            }
        }
        return Response.status(Response.Status.NOT_FOUND)
                .entity("{\"error\":\"Model not found\"}")
                .build();
    }

    // POST /api/v1/models - registers a new model
    // Part 3.1
    @POST
    public Response createModel(MachineLearningModel model) {
        // Part 3.1 - verify the workspaceId exists before accepting the model
        boolean workspaceExists = false;
        for (MLWorkspace ws : workspaceDAO.getAll()) {
            if (ws.getId().equals(model.getWorkspaceId())) {
                workspaceExists = true;
                ws.getModelIds().add(model.getId());
                break;
            }
        }

        if (!workspaceExists) {
            throw new LinkedWorkspaceNotFoundException("Workspace with ID " + model.getWorkspaceId() + " does not exist.");
        }

        // Part 3.1 - server generates the ID, client does not supply one
        model.setId("MOD-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase());
        modelDAO.add(model);

        return Response.status(Response.Status.CREATED)
                .entity(model)
                .build();
    }

    // Part 4.1 - sub-resource locator delegating to EvaluationMetricResource
    @Path("/{modelId}/metrics")
    public EvaluationMetricResource getMetricResource(@PathParam("modelId") String modelId) {
        return new EvaluationMetricResource(modelId);
    }
}
