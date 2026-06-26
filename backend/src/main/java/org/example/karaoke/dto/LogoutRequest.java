package org.example.karaoke.dto;

import org.example.karaoke.entity.UserRole;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
public class LogoutRequest {
    private String email;
    private String password;
    private UserRole role;
}
