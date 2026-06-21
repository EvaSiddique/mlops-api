# MLOps API

A RESTful API built with JAX-RS (Jersey) and Apache Tomcat for managing Machine Learning Workspaces, Models, and Evaluation Metrics. This was developed for the Client-Server Architectures coursework (5COSC022W, Referral/Deferral).

## API Overview

This project is a backend system for an AI research lab that needs to keep track of its ML Workspaces, the Models deployed inside them, and the Evaluation Metrics recorded for each Model over time. The three resources sit in a hierarchy: a Workspace belongs to a team and holds a list of Model IDs, each Model belongs to a Workspace, and each Model has its own history of Evaluation Metrics nested underneath it. The API is built entirely with JAX-RS on Apache Tomcat, with Jackson handling the conversion between Java objects and JSON. No database is used anywhere in this project, data is stored in plain ArrayLists in memory, as required by the coursework.

**Base URL:** `http://localhost:8080/MLOpsAPI/api/v1`

### Resource structure

```
/api/v1
├── /workspaces
└── /models
    └── /{modelId}/metrics
```

### Endpoints

| Method | Endpoint | Description | Status codes |
|--------|----------|--------------|---------------|
| GET | `/api/v1` | Discovery endpoint, returns API metadata | 200 |
| GET | `/api/v1/workspaces` | List all workspaces | 200 |
| POST | `/api/v1/workspaces` | Create a new workspace | 201 |
| GET | `/api/v1/workspaces/{workspaceId}` | Get one workspace | 200 / 404 |
| DELETE | `/api/v1/workspaces/{workspaceId}` | Delete a workspace, blocked if it still has models | 204 / 409 |
| GET | `/api/v1/models` | List all models, optional `?status=` filter | 200 |
| POST | `/api/v1/models` | Register a new model, checks the workspaceId exists | 201 / 422 |
| GET | `/api/v1/models/{modelId}` | Get one model | 200 / 404 |
| GET | `/api/v1/models/{modelId}/metrics` | Get the metric history for a model | 200 |
| POST | `/api/v1/models/{modelId}/metrics` | Add a new metric, blocked if the model is DEPRECATED | 201 / 403 |

## How to build and run the project

### Prerequisites
- JDK 8 or above
- Apache Maven
- NetBeans (used to develop this project, also runs Apache Tomcat for you)

### Steps

1. Clone the repository:
   ```bash
   git clone https://github.com/EvaSiddique/mlops-api.git
   cd mlops-api
   ```

2. Open the project in NetBeans:
   - File → Open Project → select the cloned `mlops-api` folder

3. Right click the project and select Clean and Build. This should finish with BUILD SUCCESS.

4. Right click the project and select Run. NetBeans will start Apache Tomcat and deploy the application automatically.

5. The API will then be available at:
   ```
   http://localhost:8080/MLOpsAPI/api/v1
   ```

If you would rather not use NetBeans, the project can also be built from the terminal with `mvn clean package`, which produces a `.war` file in the `target` folder that can be deployed to any standalone Tomcat installation.

## Sample curl commands

```bash
# Discovery endpoint
curl -X GET http://localhost:8080/MLOpsAPI/api/v1

# Create a new workspace
curl -X POST http://localhost:8080/MLOpsAPI/api/v1/workspaces \
  -H "Content-Type: application/json" \
  -d '{"id":"WS-ROBOTICS-03","teamName":"Robotics Lab","storageQuotaGb":400}'

# Get all workspaces
curl -X GET http://localhost:8080/MLOpsAPI/api/v1/workspaces

# Register a new model under an existing workspace
curl -X POST http://localhost:8080/MLOpsAPI/api/v1/models \
  -H "Content-Type: application/json" \
  -d '{"framework":"PyTorch","status":"TRAINING","latestAccuracy":0.0,"workspaceId":"WS-VISION-01"}'

# Get models filtered by status
curl -X GET "http://localhost:8080/MLOpsAPI/api/v1/models?status=DEPLOYED"

# Add a new evaluation metric to a model
curl -X POST http://localhost:8080/MLOpsAPI/api/v1/models/MOD-8832/metrics \
  -H "Content-Type: application/json" \
  -d '{"accuracyScore":0.95}'

# Try to delete a workspace that still has models (returns 409)
curl -X DELETE http://localhost:8080/MLOpsAPI/api/v1/workspaces/WS-VISION-01
```

## Report

This section only contains the written answers to the questions set out in the coursework specification.

### Part 1: Service Architecture & Setup

**Question: When returning a Java object from a method, it is automatically serialised into JSON. Explain the role of a MessageBodyWriter or a JSON provider (like Jackson) in this conversion process.**

JAX-RS methods in this project return plain Java objects such as `MLWorkspace` or `MachineLearningModel`, but HTTP responses are just streams of bytes, so something has to sit in between and turn one into the other. That is the job of a `MessageBodyWriter`. When a resource method returns an object, Jersey checks the media type declared with `@Produces` and looks for a registered writer that can handle it. Since this project includes the Jackson dependency (`jersey-media-json-jackson`), Jackson's writer is the one that gets used for `application/json`. It reads the object's getters through reflection and builds the matching JSON text without any manual conversion code being written in the resource class itself. The same thing happens in reverse when a client sends a POST request, a `MessageBodyReader` from Jackson takes the incoming JSON and turns it back into a Java object before it is passed into the method.

**Question: REST architecture dictates that APIs should be strictly 'stateless'. Define what statelessness means in this context and explain why it makes cloud APIs easier to scale horizontally across multiple servers.**

A stateless API means the server does not keep any memory of a client between one request and the next. Every request has to carry everything the server needs to process it on its own, which in this project means things like the workspaceId or modelId being included directly in the URL rather than being remembered from an earlier call. This matters a lot for scaling because if the server did remember things about a specific client, that client's future requests would need to go back to the exact same server instance every time, otherwise the server handling the request would have no idea who they are. That kind of setup is hard to scale, since a load balancer would have to keep track of which server "belongs" to which client. Because this API is stateless, any server running an identical copy of the code can handle any request from any client at any time, so servers can be added or removed freely behind a load balancer without breaking anything.

### Part 2: Workspace Management

**Question: Discuss how implementing HTTP Cache-Control headers on the GET workspaces endpoint could improve performance for the client and reduce unnecessary processing load on the server.**

The Cache-Control header tells a client how long it is allowed to reuse a response before asking the server again. If the `GET /api/v1/workspaces` endpoint sent back a header like `Cache-Control: max-age=60`, the client would be allowed to keep using the same list of workspaces for sixty seconds without making another request, since the data is unlikely to change every single second anyway. On the client side, this means a much faster response since it can just read from its own cache instead of waiting on a round trip over the network. On the server side, this reduces load because requests that get served from the client's cache never even reach the `WorkspaceResource` class, so the server does not have to repeat the same loop over the workspace list and rebuild the same JSON response over and over for data that has not actually changed.

**Question: If a client needs to verify whether a specific workspace exists but wants to save bandwidth by not downloading the entire JSON body, which HTTP method should they use instead of GET? Explain your reasoning.**

The client should use HEAD instead of GET. A HEAD request behaves the same way a GET request would in terms of the status code it returns, a 200 if the workspace exists and a 404 if it does not, but the server only sends the response headers back, never the JSON body itself. This means a client checking whether `WS-VISION-01` exists with `HEAD /api/v1/workspaces/WS-VISION-01` gets exactly the confirmation it needs from the status code alone, without the server ever transmitting the workspace's full data, including its potentially long list of model IDs. This is useful in any situation where a client just needs to confirm something exists before deciding what to do next, without paying the bandwidth cost of downloading data it has no actual use for at that point.

### Part 3: Model Operations & Linking

**Question: When creating a new Model via a POST request, it is considered best practice for the server to generate the unique id (e.g., using UUID.randomUUID()) rather than allowing the client to pass an id in their JSON payload. Discuss the security and data integrity reasons behind this architectural choice.**

There are two separate reasons this matters. From a data integrity point of view, if clients were allowed to choose their own model IDs, nothing would stop two different requests from accidentally using the same ID, which could lead to one model overwriting or clashing with another. Generating the ID on the server with `UUID.randomUUID()` removes this risk almost entirely, since the chance of two UUIDs colliding is practically zero, and the server never has to coordinate ID choices with anyone.

From a security point of view, letting clients supply their own IDs opens the door to a client deliberately guessing or reusing an ID that already belongs to another model, possibly trying to interfere with or overwrite a record they should not have access to. Since the ID is generated entirely on the server in this project, the client has no way to influence or predict what identifier a new model will be given, which keeps full control of resource identity on the server's side where it belongs.

**Question: If a user attempts to search for a framework containing spaces or special characters (e.g., ?framework=Scikit Learn & Tools), how must the client modify the URL, and why is this encoding necessary?**

The client needs to URL encode the value before sending it. A space has to become %20 and an ampersand has to become %26, so `?framework=Scikit Learn & Tools` would actually need to be sent as `?framework=Scikit%20Learn%20%26%20Tools`. This is necessary because the ampersand character already has a specific job inside a query string, it is what separates one parameter from the next, for example in `?status=ACTIVE&framework=PyTorch`. If a framework name happened to contain an unencoded ampersand, the server's parser would wrongly read it as the start of a brand new parameter rather than as part of the framework value being searched for, and the filter would break. Encoding the character tells the server to treat it as literal text rather than as part of the URL's own structure.

### Part 4: Deep Nesting with Sub-Resources

**Question: You can place annotations like @Produces(MediaType.APPLICATION_JSON) at either the class level or the individual method level. What is the benefit of class-level placement, and how does method-level overriding work?**

Placing `@Produces(MediaType.APPLICATION_JSON)` above the class itself means every method inside that class automatically produces JSON without needing to repeat the annotation above each one individually. In `WorkspaceResource` and `ModelResource`, this annotation is written once above the class, so all the GET, POST, and DELETE methods inherit it for free, which keeps the code shorter and means there is nothing to forget if a new endpoint gets added later.

Method-level placement is what lets that default get overridden for one specific case. If a single method in the class needed to return something other than JSON, adding a different `@Produces` annotation directly above that one method would take priority over the class-level setting, but only for that method, while everything else in the class would carry on using the class-level default as normal.

### Part 5: Advanced Error Handling, Exception Mapping & Logging

**Question: HTTP status codes are categorised into classes (e.g., 2xx, 4xx, 5xx). Explain fundamentally why a validation failure caused by the user providing a non-existent workspaceId must return a 4xx code rather than a 5xx code.**

The 4xx and 5xx classes exist to communicate where the fault actually lies. A 4xx code means the client's request was the cause of the problem, while a 5xx code means the server itself failed despite receiving a perfectly valid request. When a client posts a new model with a workspaceId that does not exist, the server has not failed in any way, it received a well formed request, checked it correctly, and correctly worked out that the reference inside it points to nothing real. The fault belongs entirely to the data the client chose to send, not to anything broken on the server. Returning a 500 in this case would wrongly suggest the server itself had a bug or had crashed, when really it did exactly what it was supposed to do by rejecting bad input. This is why `LinkedWorkspaceNotFoundException` in this project is mapped to a 4xx response (422 Unprocessable Entity) rather than a 500.

**Question: If an operation throws a specific custom exception (e.g., LinkedWorkspaceNotFoundException) and you also have a global ExceptionMapper<Throwable>, how does the JAX-RS runtime determine which mapper to execute?**

JAX-RS resolves this by looking for the most specific matching type in the exception's class hierarchy, rather than just picking whichever mapper happens to be registered first. `LinkedWorkspaceNotFoundException` extends `RuntimeException`, which itself extends `Throwable`. Because there is a mapper registered specifically for `LinkedWorkspaceNotFoundException`, that one is a closer match than the generic `ExceptionMapper<Throwable>`, so JAX-RS picks the specific mapper whenever that exact exception is thrown, returning the correct 422 response. The `Throwable` mapper only gets used as a fallback, for exception types that were never given their own dedicated mapper, such as an unexpected NullPointerException caused by a bug nobody anticipated. This is what allows the global mapper to act as a genuine safety net without accidentally taking over from the specific error handling already in place for the known business logic failures.

**Question: In your filter, you interact with ContainerRequestContext and ContainerResponseContext. List two pieces of crucial HTTP metadata (e.g., headers, URIs) you can extract from these contexts that are highly valuable for debugging server issues.**

From `ContainerRequestContext`, two useful pieces of metadata are the HTTP method, accessed with `getMethod()`, and the request URI, accessed with `getUriInfo().getRequestUri()`. The method shows exactly what kind of operation the client attempted, and the URI shows exactly which endpoint and parameters were targeted, including any query parameters such as `?status=DEPLOYED`. Together these let a developer reconstruct what the client was actually trying to do, which is normally the first thing needed when debugging a reported issue.

From `ContainerResponseContext`, the final HTTP status code, accessed with `getStatus()`, is equally valuable, since it confirms what the server actually decided in response. Matching the method and URI logged on the way in with the status code logged on the way out, which is exactly what the `LoggingFilter` in this project does, makes it possible to trace the full lifecycle of a single request and spot patterns such as a specific endpoint repeatedly returning an error it should not be returning.
