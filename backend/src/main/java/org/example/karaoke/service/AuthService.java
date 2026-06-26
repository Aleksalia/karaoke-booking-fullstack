package org.example.karaoke.service;

import org.example.karaoke.dto.CreateUserRequest;
import org.example.karaoke.dto.LoginRequest;
import org.example.karaoke.dto.UserDto;
import org.example.karaoke.entity.User;
import org.example.karaoke.entity.UserRole;
import org.example.karaoke.exception.AccessDeniedException;
import org.example.karaoke.exception.DuplicateUserException;
import org.example.karaoke.exception.UserNotFoundException;
import org.example.karaoke.repository.UserRepository;
import org.example.karaoke.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final TokenBlacklistService tokenBlacklistService;

    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public UserDto login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(UserNotFoundException::new);


        if (!user.getPassword().equals(request.getPassword())) {
            throw new AccessDeniedException("Неверный пароль");
        }

        if (request.getRole() != null && user.getRole() != request.getRole()) {
            throw new AccessDeniedException("Роль не соответствует");
        }

        return toDtoWithToken(user);
    }

    @Transactional
    public UserDto register(CreateUserRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateUserException();
        }

        User user = new User();
        user.setEmail(request.getEmail());


        user.setPassword(request.getPassword());
        user.setName(request.getName());

        user.setRole(UserRole.USER);
        user.setBonusPoints(0);

        return toDtoWithToken(userRepository.save(user));
    }




    public void logout(User currentUser, String token) {
        if (token == null || token.isEmpty()) {
            throw new IllegalArgumentException("Токен отсутствует");
        }

        long expirationMs = jwtTokenProvider.getExpirationTimeFromToken(token);
        tokenBlacklistService.addToBlackList(token, expirationMs);
    }

    private UserDto toDtoWithToken(User user) {
        return new UserDto(
                user.getId(),
                user.getEmail(),
                user.getName(),
                user.getRole(),
                user.getBonusPoints(),
                jwtTokenProvider.generateToken(user)
        );
    }
}
