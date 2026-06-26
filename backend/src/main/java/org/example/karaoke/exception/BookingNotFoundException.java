package org.example.karaoke.exception;

public class BookingNotFoundException extends RuntimeException {
    public BookingNotFoundException() {
        super("Бронирование не найдено");
    }

    public BookingNotFoundException(String message) {
        super(message);
    }
}
