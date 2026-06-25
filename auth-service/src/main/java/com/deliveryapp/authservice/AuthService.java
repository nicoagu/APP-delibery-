package com.deliveryapp.authservice;

import com.deliveryapp.authservice.dto.*;
import io.jsonwebtoken.Claims;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    private static final long EXPIRATION_MS = 86400000L;

    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AuthService(UserRepository userRepository, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.jwtUtil = jwtUtil;
    }

    public TokenResponseDTO login(String email, String rawPassword) {
        log.info("Intento de login — email: {}", email);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> {
                    log.warn("Login fallido — usuario no encontrado: {}", email);
                    return new RuntimeException("Usuario no encontrado");
                });
        if (!user.isActive()) {
            log.warn("Login fallido — cuenta inactiva: {}", email);
            throw new RuntimeException("Cuenta inactiva. Contacte al administrador");
        }
        if (!encoder.matches(rawPassword, user.getPassword())) {
            log.warn("Login fallido — contraseña incorrecta: {}", email);
            throw new RuntimeException("Contraseña incorrecta");
        }
        String token = jwtUtil.generateToken(user);
        log.info("Login exitoso — email: {} | rol: {}", email, user.getRole());
        return new TokenResponseDTO(token, user.getEmail(), user.getRole().name(), EXPIRATION_MS);
    }

    public User register(String email, String rawPassword, User.Role role) {
        log.info("Registro de nuevo usuario — email: {} | rol: {}", email, role);
        if (userRepository.existsByEmail(email)) {
            log.warn("Registro fallido — email ya existe: {}", email);
            throw new RuntimeException("El email ya está registrado");
        }
        User user = new User();
        user.setEmail(email);
        user.setPassword(encoder.encode(rawPassword));
        user.setRole(role);
        User saved = userRepository.save(user);
        log.info("Usuario registrado — id: {} | email: {}", saved.getId(), email);
        return saved;
    }

    public TokenValidationDTO validate(String token) {
        if (!jwtUtil.isTokenValid(token)) {
            log.debug("Token inválido o expirado");
            return new TokenValidationDTO(false, null, null, null);
        }
        Claims claims = jwtUtil.validateToken(token);
        return new TokenValidationDTO(true, claims.getSubject(),
                claims.get("role", String.class), jwtUtil.getUserId(claims));
    }
}
