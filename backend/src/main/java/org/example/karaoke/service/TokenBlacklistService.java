package org.example.karaoke.service;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TokenBlacklistService {
    private final Map<String, Long> blacklist = new ConcurrentHashMap<>();
    void addToBlackList(String token,long expirationTimeMs){
        blacklist.put(token, expirationTimeMs);
    }
    public boolean isBlacklisted(String token) {
        Long expirationTime = blacklist.get(token);
        if (expirationTime == null) {
            return false;
        }

        if (System.currentTimeMillis() > expirationTime) {
            blacklist.remove(token);
            return false;
        }
        return true;
    }


    public void cleanExpired() {
        blacklist.entrySet().removeIf(entry ->
                System.currentTimeMillis() > entry.getValue()
        );
    }
}
