package org.example.karaoke.exception;

public class DuplicateUserException extends RuntimeException {
    public DuplicateUserException() {
        super("Пользователь с таким email или именем уже существует");
    }
}
