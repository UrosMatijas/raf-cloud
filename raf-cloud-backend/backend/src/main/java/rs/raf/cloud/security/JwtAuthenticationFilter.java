package rs.raf.cloud.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;
import rs.raf.cloud.model.User;
import rs.raf.cloud.repository.UserRepository;

import java.io.IOException;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Component
@org.springframework.core.annotation.Order(1)
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    private final CurrentUserService currentUserService;

    @Autowired
    public JwtAuthenticationFilter(JwtUtil jwtUtil, UserRepository userRepository, CurrentUserService currentUserService) {
        this.jwtUtil = jwtUtil;
        this.userRepository = userRepository;
        this.currentUserService = currentUserService;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        String path = request.getServletPath();
        return path.equals("/api/auth/login") || path.startsWith("/ws") || path.startsWith("/topic") || path.startsWith("/app");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        try {
            String header = request.getHeader("Authorization");
            if (StringUtils.hasText(header) && header.startsWith("Bearer ")) {
                String token = header.substring(7);
                try {
                    Claims claims = jwtUtil.parseToken(token);
                    String userId = claims.get("userId", String.class);
                    Optional<User> opt = userRepository.findById(UUID.fromString(userId));
                    opt.ifPresent(currentUserService::set);
                } catch (JwtException | IllegalArgumentException ignored) {
                }
            }
            filterChain.doFilter(request, response);
        } finally {
            currentUserService.clear();
        }
    }
}