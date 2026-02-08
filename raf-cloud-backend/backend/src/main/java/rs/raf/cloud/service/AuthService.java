package rs.raf.cloud.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import rs.raf.cloud.model.User;
import rs.raf.cloud.repository.UserRepository;
import rs.raf.cloud.security.JwtUtil;
import rs.raf.cloud.security.UnauthenticatedException;

import java.util.HashMap;
import java.util.Map;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Autowired
    public AuthService(UserRepository userRepository, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
        this.jwtUtil = jwtUtil;
    }

    public Map<String, Object> login(String email, String password) {
        User user = userRepository.findByEmail(email).orElseThrow(UnauthenticatedException::new);
        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new UnauthenticatedException();
        }
        String token = jwtUtil.generateToken(user);
        Map<String, Object> res = new HashMap<>();
        res.put("token", token);
        res.put("userId", user.getId().toString());
        res.put("email", user.getEmail());
        res.put("admin", user.isAdmin());
        res.put("permissions", user.getPermissions());
        return res;
    }
}