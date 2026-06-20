package com.example.exception;

import com.example.model.ErrorMessage;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.Status;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

// Part 5.3 - maps ModelDeprecatedException to HTTP 403 Forbidden
@Provider
public class ModelDeprecatedExceptionMapper implements ExceptionMapper<ModelDeprecatedException> {

    @Override
    public Response toResponse(ModelDeprecatedException exception) {
        ErrorMessage errorMessage = new ErrorMessage(
                exception.getMessage(),
                403,
                "https://myuniversity.edu/api/docs/errors"
        );

        return Response.status(Status.FORBIDDEN)
                .entity(errorMessage)
                .build();
    }
}
