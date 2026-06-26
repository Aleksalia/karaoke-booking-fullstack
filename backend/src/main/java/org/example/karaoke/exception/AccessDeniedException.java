package org.example.karaoke.exception;

public class AccessDeniedException extends RuntimeException {
    public AccessDeniedException() {
        super("Доступ запрещён");
    }

    public AccessDeniedException(String message) {
        super(message);
    }
}
