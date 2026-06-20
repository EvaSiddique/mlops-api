/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.example.exception;

// Part 5.2 - thrown when a model references a workspaceId that does not exist
public class LinkedWorkspaceNotFoundException extends RuntimeException {

    public LinkedWorkspaceNotFoundException(String message) {
        super(message);
    }
}
