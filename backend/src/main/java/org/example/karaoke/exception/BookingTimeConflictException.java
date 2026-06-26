package org.example.karaoke.exception;

public class BookingTimeConflictException extends RuntimeException {
    public BookingTimeConflictException() {
        super("Время бронирования пересекается с существующей бронью");
    }

    public BookingTimeConflictException(String message) {
        super(message);
    }
}
