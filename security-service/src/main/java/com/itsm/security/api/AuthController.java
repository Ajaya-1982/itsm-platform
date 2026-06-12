package com.itsm.security.api;

import com.itsm.security.domain.model.SecurityContext;
import com.itsm.security.domain.model.User;
import com.itsm.security.infrastructure.JwtTokenProvider;
import com.itsm.security.infrastructure.SecurityRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final SecurityRepository.UserRepo userRepo;
    private final JwtTokenProvider jwtTokenProvider;
    private final PasswordEncoder passwordEncoder;

    public AuthController(SecurityRepository.UserRepo userRepo,
                           JwtTokenProvider jwtTokenProvider,
                           PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.jwtTokenProvider = jwtTokenProvider;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        User user = userRepo.findByUsernameAndTenantId(
                        request.username(), request.tenantId())
                .orElseThrow(() -> new com.itsm.common.exception.SecurityException(
                        "Invalid credentials"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new com.itsm.common.exception.SecurityException("Invalid credentials");
        }

        if (!user.isActive()) {
            throw new com.itsm.common.exception.SecurityException(
                    "Account is " + user.getStatus().toLowerCase());
        }

        Set<String> accessibleTenants = Set.of(user.getTenantId());
        String accessToken = jwtTokenProvider.generateAccessToken(user, accessibleTenants);
        String refreshToken = jwtTokenProvider.generateRefreshToken(user);

        return ResponseEntity.ok(Map.of(
                "access_token", accessToken,
                "refresh_token", refreshToken,
                "token_type", "Bearer",
                "tenant_id", user.getTenantId(),
                "expires_in", 86400
        ));
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@RequestBody Map<String, String> body) {
        String refreshToken = body.get("refresh_token");
        var claims = jwtTokenProvider.validateToken(refreshToken);
        User user = userRepo.findByUsernameAndTenantId(
                        claims.getSubject(), claims.get("tenant_id", String.class))
                .orElseThrow(() -> new com.itsm.common.exception.SecurityException(
                        "User not found"));

        Set<String> tenants = Set.of(user.getTenantId());
        return ResponseEntity.ok(Map.of(
                "access_token", jwtTokenProvider.generateAccessToken(user, tenants),
                "token_type", "Bearer"
        ));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout() {
        // Stateless JWT — logout is handled client-side by discarding the token
        return ResponseEntity.ok(Map.of("message", "Logged out"));
    }

    public record LoginRequest(String username, String password, String tenantId) {}
}
