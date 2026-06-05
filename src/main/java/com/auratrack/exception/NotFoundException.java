package com.auratrack.exception;
public class NotFoundException extends RuntimeException {
    public NotFoundException(String msg) { super(msg); }
    public NotFoundException(String t, Long id) { super(t + " not found: " + id); }
}
