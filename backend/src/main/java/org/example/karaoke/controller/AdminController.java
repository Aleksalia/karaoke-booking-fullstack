package org.example.karaoke.controller;


import org.example.karaoke.entity.User;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @GetMapping("/stats")
    public Map<String,String> getStats (@AuthenticationPrincipal User currentUser){
        return Map.of("message", "Admin-Stats", "admin", currentUser.getEmail());
    }
}
