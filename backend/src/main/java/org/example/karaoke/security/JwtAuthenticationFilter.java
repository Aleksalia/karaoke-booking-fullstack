package org.example.karaoke.security;

import org.example.karaoke.entity.User;
import org.example.karaoke.entity.UserRole;
import org.example.karaoke.repository.UserRepository;
import org.example.karaoke.service.TokenBlacklistService;
import org.example.karaoke.service.UserCacheService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtTokenProvider tokenProvider;
    private final UserRepository userRepository;
    private final TokenExtractor tokenExtractor;
    private final UserCacheService userCacheService;
    private final TokenBlacklistService tokenBlacklistService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String token = tokenExtractor.extractToken(request);

        if (StringUtils.hasText(token) && tokenProvider.validateToken(token)) {

            Long userId = tokenProvider.getUserIdFromToken(token);
            String email = tokenProvider.getEmailFromToken(token);
            String name = tokenProvider.getNameFromToken(token);
            String role = tokenProvider.getRoleFromToken(token);

            User user = new User();
            user.setId(userId);
            user.setEmail(email);
            user.setName(name);
            user.setRole(UserRole.valueOf(role));

            if (tokenBlacklistService.isBlacklisted(token)) {
                filterChain.doFilter(request, response);
                return;
            }

            Integer bonus = userCacheService.getBonusPoints(userId);
            user.setBonusPoints(bonus != null ? bonus : 0);

            if (user != null) {
                List<SimpleGrantedAuthority> authorities = List.of(
                        new SimpleGrantedAuthority("ROLE_" + user.getRole().name())
                );

                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(user, null, authorities);
                authentication.setDetails(token);
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        }

        filterChain.doFilter(request, response);
    }

    private String getTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7).trim();
        }
        return null;
    }
}
