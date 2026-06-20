package com.example.exception;

// Part 5.3 - thrown when a metric is posted to a model with status DEPRECATED
public class ModelDeprecatedException extends RuntimeException {

    public ModelDeprecatedException(String message) {
        super(message);
    }
}
