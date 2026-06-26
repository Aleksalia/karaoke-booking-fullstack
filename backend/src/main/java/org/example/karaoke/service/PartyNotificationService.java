package org.example.karaoke.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.karaoke.entity.Booking;
import org.example.karaoke.entity.NotificationStatus;
import org.example.karaoke.entity.PartyNotification;
import org.example.karaoke.repository.PartyNotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class PartyNotificationService {
    private final PartyNotificationRepository partyNotificationRepository;

    @Transactional
    public void notifyBookingCreated(Booking booking) {

        PartyNotification notification = new PartyNotification();
        notification.setBooking(booking);
        notification.setPayload(createPayload(booking));
        notification.setStatus(NotificationStatus.SUCCESS);
        partyNotificationRepository.save(notification);
    }

    private String createPayload(Booking booking) {
        try {
            Map<String, Object> payload = Map.of(
                    "bookingId", booking.getId(),
                    "roomId", booking.getRoom().getId(),
                    "userId", booking.getUser().getId(),
                    "date", booking.getBookingDate().toString(),
                    "startTime", booking.getStartTime().toString(),
                    "durationHours", booking.getDurationHours(),
                    "status", booking.getStatus().toString()
            );
            return new ObjectMapper().writeValueAsString(payload);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Ошибка сериализации payload", e);
        }
    }
}
