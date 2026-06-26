package org.example.karaoke.controller;

import org.example.karaoke.dto.BookingDto;
import org.example.karaoke.dto.BookingRequest;
import org.example.karaoke.entity.BookingStatus;
import org.example.karaoke.entity.User;
import org.example.karaoke.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class BookingController {
    private final BookingService bookingService;

    @PostMapping("/bookings")
    public BookingDto createBooking(@AuthenticationPrincipal User currentUser,
                                    @Valid @RequestBody BookingRequest request) {
        return bookingService.createBooking(currentUser, request);
    }

    @GetMapping("/bookings")
    public List<BookingDto> getAllBookings(@AuthenticationPrincipal User currentUser) {
        return bookingService.getAllBookings(currentUser);
    }


    @GetMapping("/rooms/{roomId}/bookings")
    public List<BookingDto> getActiveBookingsByRoomAndDate(@PathVariable Long roomId,
                                                           @RequestParam LocalDate date) {
        return bookingService.getActiveBookingsByRoomAndDate(roomId, date);
    }

    @GetMapping("/bookings/user/{userId}")
    public List<BookingDto> getBookingsByUser(@AuthenticationPrincipal User currentUser,
                                              @PathVariable Long userId) {
        return bookingService.getBookingsByUser(currentUser, userId);
    }

    @DeleteMapping("/bookings/{id}")
    public void cancelBooking(@AuthenticationPrincipal User currentUser,
                              @PathVariable Long id) {
        bookingService.cancelBooking(currentUser, id);
    }

    @PatchMapping("/bookings/{id}/status")
    public BookingDto changeStatus(@AuthenticationPrincipal User currentUser,
                                   @PathVariable Long id,
                                   @RequestParam BookingStatus status) {
        return bookingService.changeStatus(currentUser, id, status);
    }

    @PostMapping("/users/{userId}/bonus")
    public void addBonus(@AuthenticationPrincipal User currentUser,
                         @PathVariable Long userId,
                         @RequestParam Integer amount) {
        bookingService.addBonus(currentUser, userId, amount);
    }

    @DeleteMapping("/users/{userId}/bonus")
    public void removeBonus(@AuthenticationPrincipal User currentUser,
                            @PathVariable Long userId,
                            @RequestParam Integer amount) {
        bookingService.removeBonus(currentUser, userId, amount);
    }
}
