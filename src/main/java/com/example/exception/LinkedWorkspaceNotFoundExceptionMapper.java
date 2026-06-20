package com.example.exception;

import com.example.model.ErrorMessage;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

// Part 5.2 - maps LinkedWorkspaceNotFoundException to HTTP 422 Unprocessable Entity
@Provider
public class LinkedWorkspaceNotFoundExceptionMapper implements ExceptionMapper<LinkedWorkspaceNotFoundException> {

    @Override
    public Response toResponse(LinkedWorkspaceNotFoundException exception) {
        ErrorMessage errorMessage = new ErrorMessage(
                exception.getMessage(),
                422,
                "https://myuniversity.edu/api/docs/errors"
        );

        return Response.status(422)
                .entity(errorMessage)
                .build();
    }
}
