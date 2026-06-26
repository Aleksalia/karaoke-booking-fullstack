package org.example.karaoke.dto;

import org.example.karaoke.entity.BookingStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Getter
@Setter
public class BookingDto {
    private Long id;
    private Long roomId;
    private String roomName;
    private Long userId;
    private String userEmail;
    private LocalDate bookingDate;
    private LocalTime startTime;
    private Integer durationHours;
    private Integer guests;
    private BookingStatus status;
    private Integer totalPrice;
    private String specialRequests;
    private LocalDateTime createdAt;
}
