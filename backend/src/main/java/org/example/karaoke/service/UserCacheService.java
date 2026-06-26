package org.example.karaoke.service;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class UserCacheService {
    private final Map<Long, Integer> bonusCache = new ConcurrentHashMap<>();

    public Integer getBonusPoints(Long userId) {
        return bonusCache.get(userId);
    }

    public void updateBonusPoints(Long userId, Integer newBonus) {
        bonusCache.put(userId, newBonus);
    }
}
