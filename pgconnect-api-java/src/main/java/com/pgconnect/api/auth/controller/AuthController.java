package com.pgconnect.api.auth.controller;

import com.pgconnect.api.auth.model.User;
import com.pgconnect.api.auth.model.Pg;
import com.pgconnect.api.auth.service.AuthService;
import com.pgconnect.api.auth.service.JwtService;
import com.pgconnect.api.common.ApiErrorBody;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;
    private final JwtService jwtService;

    public AuthController(AuthService authService, JwtService jwtService) {
        this.authService = authService;
        this.jwtService = jwtService;
    }

    // --- Register ---

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest req) {
        try {
            User user;
            switch (req.mode()) {
                case "OWNER" -> user = authService.registerOwner(req.email());
                case "RESIDENT" -> user = authService.registerResident(req.email(), req.pgJoinCode());
                case "CARETAKER" -> user = authService.registerCaretaker(req.email(), req.inviteCode());
                default -> {
                    return ResponseEntity.badRequest().body(
                        ApiErrorBody.of("INVALID_MODE", "Invalid registration mode", List.of(), "")
                    );
                }
            }
            // Request OTP for the new user
            authService.requestOtp(user.getEmail());
            return ResponseEntity.ok(Map.of("message", "OTP sent", "userId", user.getId()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(
                ApiErrorBody.of("REGISTRATION_FAILED", e.getMessage(), List.of(), "")
            );
        }
    }

    // --- Login (request OTP) ---

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req) {
        authService.requestOtp(req.email());
        // Always return success to prevent enumeration
        return ResponseEntity.ok(Map.of("message", "If an account exists, an OTP has been sent"));
    }

    // --- Verify OTP ---

    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyOtp(@RequestBody VerifyOtpRequest req) {
        AuthService.OtpVerifyResult result = authService.verifyOtp(req.email(), req.otp());
        if (!result.success()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                ApiErrorBody.of("INVALID_OTP", "Invalid or expired OTP", List.of(), "")
            );
        }
        return ResponseEntity.ok(Map.of(
            "accessToken", result.accessToken(),
            "refreshToken", result.refreshToken()
        ));
    }

    // --- Refresh ---

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@RequestBody RefreshRequest req) {
        AuthService.RefreshResult result = authService.refresh(req.refreshToken());
        if (!result.success()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                ApiErrorBody.of("INVALID_REFRESH_TOKEN", "Invalid or expired refresh token", List.of(), "")
            );
        }
        return ResponseEntity.ok(Map.of(
            "accessToken", result.accessToken(),
            "refreshToken", result.refreshToken()
        ));
    }

    // --- Logout ---

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestBody RefreshRequest req) {
        authService.logout(req.refreshToken());
        return ResponseEntity.ok(Map.of("message", "Logged out"));
    }

    // --- GET /me ---

    @GetMapping("/me")
    public ResponseEntity<?> me(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        try {
            var claims = jwtService.parseAccessToken(token);
            String userId = claims.getSubject();
            User user = authService.getMe(userId);
            if (user == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    ApiErrorBody.of("USER_NOT_FOUND", "User not found", List.of(), "")
                );
            }
            return ResponseEntity.ok(Map.of(
                "id", user.getId(),
                "email", user.getEmail(),
                "role", user.getRole(),
                "status", user.getStatus(),
                "pgId", user.getPgId() != null ? user.getPgId() : "",
                "pgIds", user.getPgIds()
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                ApiErrorBody.of("INVALID_TOKEN", "Invalid or expired token", List.of(), "")
            );
        }
    }

    // --- Create PG (Owner onboarding) ---

    @PostMapping("/pgs")
    public ResponseEntity<?> createPg(@RequestHeader("Authorization") String authHeader,
                                      @RequestBody CreatePgRequest req) {
        String token = authHeader.replace("Bearer ", "");
        try {
            var claims = jwtService.parseAccessToken(token);
            String userId = claims.getSubject();
            Pg pg = authService.createPg(userId, req.name());
            return ResponseEntity.ok(Map.of(
                "id", pg.getId(),
                "name", pg.getName(),
                "joinCode", pg.getJoinCode()
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                ApiErrorBody.of("CREATE_PG_FAILED", e.getMessage(), List.of(), "")
            );
        }
    }

    // --- Create caretaker invite ---

    @PostMapping("/pgs/{pgId}/caretaker-invites")
    public ResponseEntity<?> createCaretakerInvite(@RequestHeader("Authorization") String authHeader,
                                                   @PathVariable String pgId) {
        String token = authHeader.replace("Bearer ", "");
        try {
            var claims = jwtService.parseAccessToken(token);
            String userId = claims.getSubject();
            String code = authService.createCaretakerInvite(userId, pgId);
            return ResponseEntity.ok(Map.of("inviteCode", code));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                ApiErrorBody.of("INVITE_FAILED", e.getMessage(), List.of(), "")
            );
        }
    }

    // --- Rotate join code ---

    @PostMapping("/pgs/{pgId}/rotate-join-code")
    public ResponseEntity<?> rotateJoinCode(@RequestHeader("Authorization") String authHeader,
                                            @PathVariable String pgId) {
        String token = authHeader.replace("Bearer ", "");
        try {
            var claims = jwtService.parseAccessToken(token);
            String userId = claims.getSubject();
            String newCode = authService.rotateJoinCode(userId, pgId);
            return ResponseEntity.ok(Map.of("joinCode", newCode));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                ApiErrorBody.of("ROTATE_FAILED", e.getMessage(), List.of(), "")
            );
        }
    }

    // --- Code-based login (no email/OTP) ---

    @PostMapping("/login-with-code")
    public ResponseEntity<?> loginWithCode(@RequestBody LoginWithCodeRequest req) {
        AuthService.CodeLoginResult result = authService.loginWithCode(req.code(), req.role());
        if (!result.success()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                ApiErrorBody.of("INVALID_CODE", "Invalid login code", List.of(), "")
            );
        }
        return ResponseEntity.ok(Map.of(
            "accessToken", result.accessToken(),
            "refreshToken", result.refreshToken(),
            "role", result.role(),
            "status", result.status()
        ));
    }

    // --- DTOs ---

    public record RegisterRequest(String mode, String email, String pgJoinCode, String inviteCode) {}
    public record LoginRequest(String email) {}
    public record VerifyOtpRequest(String email, String otp) {}
    public record LoginWithCodeRequest(String code, String role) {}
    public record RefreshRequest(String refreshToken) {}
    public record CreatePgRequest(String name) {}
}
