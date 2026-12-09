package com.trupper.service;

public class NotFoundException extends RuntimeException {
    public NotFoundException(String what, Long id) {
        super(what + " " + id + " not found");
    }

    public NotFoundException(String message) {
        super(message);
    }
}
