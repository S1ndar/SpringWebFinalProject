package org.example.springwebfinalproject.Exceptions;


public abstract class ResourceNotFoundException extends RuntimeException {
    private final String title;

    protected ResourceNotFoundException(String title, String message) {
        super(message);
        this.title = title;
    }

    public String getTitle() {
        return title;
    }
}