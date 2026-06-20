package com.example.resource;

import com.example.dao.GenericDAO;
import com.example.dao.MockDatabase;
import com.example.exception.WorkspaceNotEmptyException;
import com.example.model.MLWorkspace;
import java.util.List;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

// Part 2 - manages the /api/v1/workspaces collection
@Path("/workspaces")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class WorkspaceResource {

    private GenericDAO<MLWorkspace> workspaceDAO = new GenericDAO<>(MockDatabase.WORKSPACES);

    // GET /api/v1/workspaces - returns all workspaces
    // Part 2.1
    @GET
    public Response getAllWorkspaces() {
        List<MLWorkspace> workspaces = workspaceDAO.getAll();
        return Response.ok(workspaces).build();
    }

    // GET /api/v1/workspaces/{workspaceId} - returns a specific workspace
    // Part 2.1
    @GET
    @Path("/{workspaceId}")
    public Response getWorkspaceById(@PathParam("workspaceId") String workspaceId) {
        for (MLWorkspace ws : workspaceDAO.getAll()) {
            if (ws.getId().equals(workspaceId)) {
                return Response.ok(ws).build();
            }
        }
        return Response.status(Response.Status.NOT_FOUND)
                .entity("{\"error\":\"Workspace not found\"}")
                .build();
    }

    // POST /api/v1/workspaces - creates a new workspace
    // Part 2.1
    @POST
    public Response createWorkspace(MLWorkspace workspace) {
        workspaceDAO.add(workspace);
        return Response.status(Response.Status.CREATED)
                .entity(workspace)
                .build();
    }

    // DELETE /api/v1/workspaces/{workspaceId} - deletes a workspace
    // Part 2.2
    @DELETE
    @Path("/{workspaceId}")
    public Response deleteWorkspace(@PathParam("workspaceId") String workspaceId) {
        for (MLWorkspace ws : workspaceDAO.getAll()) {
            if (ws.getId().equals(workspaceId)) {
                // Safety check - cannot delete if models are still assigned
                if (!ws.getModelIds().isEmpty()) {
                    throw new WorkspaceNotEmptyException("Workspace " + workspaceId + " still has models assigned and cannot be deleted.");
                }
                workspaceDAO.delete(ws);
                return Response.noContent().build();
            }
        }
        return Response.status(Response.Status.NOT_FOUND)
                .entity("{\"error\":\"Workspace not found\"}")
                .build();
    }
}