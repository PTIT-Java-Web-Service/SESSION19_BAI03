package com.re.ss19.controller;

import com.re.ss19.entity.RefreshToken;
import com.re.ss19.service.RefreshTokenService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final RefreshTokenService refreshTokenService;

    public AuthController(RefreshTokenService refreshTokenService) {
        this.refreshTokenService = refreshTokenService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> request) {
        Long userId = Long.parseLong(request.get("userId"));
        String deviceId = request.getOrDefault("deviceId", java.util.UUID.randomUUID().toString());
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(userId, deviceId);
        return ResponseEntity.ok(Map.of(
            "refreshToken", refreshToken.getToken(),
            "deviceId", deviceId,
            "message", "Login successful"
        ));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestBody Map<String, String> request) {
        Long userId = Long.parseLong(request.get("userId"));
        String deviceId = request.get("deviceId");
        if (deviceId == null || deviceId.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "deviceId is required"));
        }
        refreshTokenService.revokeByDevice(userId, deviceId);
        return ResponseEntity.ok(Map.of("message", "Logged out from device: " + deviceId));
    }

    @PostMapping("/logoutAllDevices")
    public ResponseEntity<?> logoutAllDevices(@RequestBody Map<String, String> request) {
        Long userId = Long.parseLong(request.get("userId"));
        refreshTokenService.revokeAllForUser(userId);
        return ResponseEntity.ok(Map.of("message", "Logged out from all devices for user: " + userId));
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(@RequestBody Map<String, String> request) {
        String refreshTokenValue = request.get("refreshToken");
        Optional<RefreshToken> optToken = refreshTokenService.findByToken(refreshTokenValue);
        if (optToken.isEmpty()) {
            return ResponseEntity.status(401).body(Map.of("error", "Refresh token not found"));
        }
        RefreshToken token = optToken.get();
        if (!refreshTokenService.isTokenValid(token)) {
            return ResponseEntity.status(401).body(Map.of("error", "Refresh token is revoked or expired"));
        }
        String deviceId = token.getDeviceId();
        RefreshToken newToken = refreshTokenService.createRefreshToken(token.getUserId(), deviceId);
        return ResponseEntity.ok(Map.of(
            "refreshToken", newToken.getToken(),
            "deviceId", deviceId
        ));
    }
}
