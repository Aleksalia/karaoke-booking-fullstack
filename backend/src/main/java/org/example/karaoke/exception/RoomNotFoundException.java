package org.example.karaoke.exception;

public class RoomNotFoundException extends RuntimeException {
    public RoomNotFoundException() {
        super("Зал не найден");
    }

    public RoomNotFoundException(String message) {
        super(message);
    }
}
