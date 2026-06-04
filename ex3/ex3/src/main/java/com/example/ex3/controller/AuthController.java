package com.example.ex3.controller;

import com.example.ex3.dto.LogoutRequest;
import com.example.ex3.dto.RefreshTokenResponse;
import com.example.ex3.entity.RefreshToken;
import com.example.ex3.service.RefreshTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final RefreshTokenService refreshTokenService;

    @PostMapping("/create-refresh-token")
    public ResponseEntity<RefreshTokenResponse> createRefreshToken(
            @RequestParam Long userId,
            @RequestHeader(value = "Device-Id", required = false) String deviceId
    ) {
        RefreshToken refreshToken =
                refreshTokenService.createRefreshToken(userId, deviceId);

        return ResponseEntity.ok(
                new RefreshTokenResponse(
                        refreshToken.getToken(),
                        refreshToken.getDeviceId()
                )
        );
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(
            @RequestBody LogoutRequest request
    ) {
        refreshTokenService.logoutCurrentDevice(
                request.getUserId(),
                request.getDeviceId()
        );

        return ResponseEntity.ok(
                Map.of("message", "Đã đăng xuất thiết bị hiện tại")
        );
    }

    @PostMapping("/logoutAllDevices")
    public ResponseEntity<Map<String, String>> logoutAllDevices(
            @RequestParam Long userId
    ) {
        refreshTokenService.logoutAllDevices(userId);

        return ResponseEntity.ok(
                Map.of("message", "Đã đăng xuất tất cả thiết bị")
        );
    }

    @DeleteMapping("/clean-expired-refresh-tokens")
    public ResponseEntity<Map<String, String>> cleanExpiredRefreshTokens() {
        refreshTokenService.cleanExpiredRefreshTokens();

        return ResponseEntity.ok(
                Map.of("message", "Đã dọn dẹp Refresh Token hết hạn")
        );
    }
}