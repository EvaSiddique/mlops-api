package com.example.exception;

// Part 5.1 - thrown when a workspace deletion is attempted while models are still assigned
public class WorkspaceNotEmptyException extends RuntimeException {

    public WorkspaceNotEmptyException(String message) {
        super(message);
    }
}
