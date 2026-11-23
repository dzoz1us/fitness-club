package ru.mirea.fitness.backend.dto;

public class BulkClientResponse {

    private int requested;
    private int processed;
    private String message;

    public BulkClientResponse() {
    }

    public BulkClientResponse(int requested, int processed, String message) {
        this.requested = requested;
        this.processed = processed;
        this.message = message;
    }

    public int getRequested() {
        return requested;
    }

    public int getProcessed() {
        return processed;
    }

    public String getMessage() {
        return message;
    }
}