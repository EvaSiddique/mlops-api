package com.example;

import javax.ws.rs.ApplicationPath;
import javax.ws.rs.core.Application;

// Part 1.1 - Application subclass establishing the API's versioned entry point
@ApplicationPath("/api/v1")
public class MLOpsApplication extends Application {
}