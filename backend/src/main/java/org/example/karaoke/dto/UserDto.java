package org.example.karaoke.dto;

import org.example.karaoke.entity.UserRole;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class UserDto {
    private Long id;
    private String email;
    private String name;
    private UserRole role;
    private Integer bonusPoints;
    private String token;
}
