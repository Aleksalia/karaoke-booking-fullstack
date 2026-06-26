package org.example.karaoke.repository;

import org.example.karaoke.entity.PartyNotification;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PartyNotificationRepository extends JpaRepository<PartyNotification, Long> {
}
