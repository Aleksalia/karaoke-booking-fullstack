package org.example.karaoke.repository;

import org.example.karaoke.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

import org.example.karaoke.entity.BookingStatus;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByUserId(Long userId);
    List<Booking> findByRoomIdAndBookingDate(Long roomId, LocalDate bookingDate);
    List<Booking> findByRoomIdAndStatusIn(Long roomId, List<BookingStatus> statuses);
    List<Booking> findByBookingDate(LocalDate bookingDate);
    boolean existsByBookingDate(LocalDate bookingDate);
}
