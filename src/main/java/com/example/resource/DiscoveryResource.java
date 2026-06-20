package com.example.resource;

import java.util.HashMap;
import java.util.Map;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

// Part 1.2 - root discovery endpoint returning API metadata
@Path("/")
@Produces(MediaType.APPLICATION_JSON)
public class DiscoveryResource {

    // GET /api/v1 - returns version, contact details and a map of resource collections
    @GET
    public Response getApiInfo() {
        Map<String, Object> info = new HashMap<>();

        // API versioning info
        info.put("version", "1.0");
        info.put("name", "MLOps Pipeline Management API");
        info.put("description", "A RESTful API for managing ML Workspaces and Models");

        // Admin contact details
        info.put("contact", "admin@mlops.com");

        // Map of resource links
        Map<String, String> resources = new HashMap<>();
        resources.put("workspaces", "/api/v1/workspaces");
        resources.put("models", "/api/v1/models");
        resources.put("metrics", "/api/v1/models/{modelId}/metrics");
        info.put("resources", resources);

        return Response.ok(info).build();
    }
}
