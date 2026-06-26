package org.example.karaoke.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
public class BookingRequest {
    @NotNull(message = "ID зала обязателен")
    private Long roomId;

    @NotNull(message = "ID пользователя обязателен")
    private Long userId;

    @NotNull(message = "Дата бронирования обязательна")
    @FutureOrPresent(message = "Дата не может быть в прошлом")
    private LocalDate bookingDate;

    @NotNull(message = "Время начала обязательно")
    private LocalTime startTime;

    @NotNull(message = "Длительность обязательна")
    @Min(value = 1, message = "Длительность не может быть меньше 1 часа")
    @Max(value = 4, message = "Длительность не может быть больше 4 часов")
    private Integer durationHours;

    @NotNull(message = "Количество гостей обязательно")
    @Min(value = 1, message = "Гостей должно быть хотя бы 1")
    private Integer guests;

    private String specialRequests;

}
