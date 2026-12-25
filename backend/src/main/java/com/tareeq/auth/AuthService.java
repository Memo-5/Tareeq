package com.tareeq.auth;

import com.tareeq.audit.AuditService;
import com.tareeq.common.ApiException;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Handles user registration, login, and password verification.
 */
@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuditService auditService;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       AuditService auditService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.auditService = auditService;
    }

    @Transactional
    public AuthDtos.AuthResponse register(AuthDtos.RegisterRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        HttpServletRequest httpRequest = currentRequest();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            log.warn("Registration conflict for email={}", normalizedEmail);
            auditService.recordEvent(httpRequest, "AUTH_FAILURE", 409,
                    "Registration failed: email already exists", normalizedEmail, "An account with this email already exists.");
            throw ApiException.conflict("An account with this email already exists.");
        }

        User user = new User();
        user.setEmail(normalizedEmail);
        user.setFullName(request.fullName().trim());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole("LEARNER");

        User saved = userRepository.save(user);
        log.info("Registered new user id={} email={}", saved.getId(), saved.getEmail());
        auditService.recordEvent(httpRequest, "AUTH_SUCCESS", 201,
                "User registered", saved.getEmail(), null);
        return new AuthDtos.AuthResponse(jwtService.generateToken(saved), AuthDtos.UserSummary.from(saved));
    }

    @Transactional(readOnly = true)
    public AuthDtos.AuthResponse login(AuthDtos.LoginRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        HttpServletRequest httpRequest = currentRequest();
        User user = userRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() -> {
                    log.warn("Failed login attempt (unknown email={})", normalizedEmail);
                    auditService.recordEvent(httpRequest, "AUTH_FAILURE", 401,
                            "Login failed: unknown email", normalizedEmail, "Invalid email or password.");
                    return ApiException.unauthorized("Invalid email or password.");
                });

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            log.warn("Failed login attempt (bad password) for email={}", normalizedEmail);
            auditService.recordEvent(httpRequest, "AUTH_FAILURE", 401,
                    "Login failed: invalid password", normalizedEmail, "Invalid email or password.");
            throw ApiException.unauthorized("Invalid email or password.");
        }

        log.info("User logged in id={} email={}", user.getId(), user.getEmail());
        auditService.recordEvent(httpRequest, "AUTH_SUCCESS", 200,
                "User logged in", user.getEmail(), null);
        return new AuthDtos.AuthResponse(jwtService.generateToken(user), AuthDtos.UserSummary.from(user));
    }

    private HttpServletRequest currentRequest() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs) {
            return attrs.getRequest();
        }
        return null;
    }
}
