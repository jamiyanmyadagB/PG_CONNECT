package com.pgconnect.api.auth.service;

import com.pgconnect.api.auth.model.User;
import com.pgconnect.api.auth.model.Pg;
import com.pgconnect.api.auth.model.RefreshToken;
import com.pgconnect.api.auth.model.CaretakerInvite;
import com.pgconnect.api.auth.repository.UserRepository;
import com.pgconnect.api.auth.repository.PgRepository;
import com.pgconnect.api.auth.repository.RefreshTokenRepository;
import com.pgconnect.api.auth.repository.CaretakerInviteRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PgRepository pgRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final CaretakerInviteRepository caretakerInviteRepository;
    private final JwtService jwtService;
    private final OtpSender otpSender;
    private final PasswordEncoder passwordEncoder;
    private final int maxOtpAttempts;
    private final long otpExpiryMinutes;
    private final long refreshTokenDays;
    private final boolean demoOtpEnabled;
    private final String demoOtp;

    public AuthService(UserRepository userRepository,
                      PgRepository pgRepository,
                      RefreshTokenRepository refreshTokenRepository,
                      CaretakerInviteRepository caretakerInviteRepository,
                      JwtService jwtService,
                      OtpSender otpSender,
                      PasswordEncoder passwordEncoder,
                      @Value("${app.auth.max-otp-attempts:5}") int maxOtpAttempts,
                      @Value("${app.auth.otp-expiry-minutes:5}") long otpExpiryMinutes,
                      @Value("${app.auth.refresh-token-days:30}") long refreshTokenDays,
                      @Value("${app.auth.demo-otp-enabled:false}") boolean demoOtpEnabled,
                      @Value("${app.auth.demo-otp:000000}") String demoOtp) {
        this.userRepository = userRepository;
        this.pgRepository = pgRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.caretakerInviteRepository = caretakerInviteRepository;
        this.jwtService = jwtService;
        this.otpSender = otpSender;
        this.passwordEncoder = passwordEncoder;
        this.maxOtpAttempts = maxOtpAttempts;
        this.otpExpiryMinutes = otpExpiryMinutes;
        this.refreshTokenDays = refreshTokenDays;
        this.demoOtpEnabled = demoOtpEnabled;
        this.demoOtp = demoOtp;
    }

    // --- Registration ---

    public User registerOwner(String email) {
        User existing = userRepository.findByEmail(email).orElse(null);
        if (existing != null) {
            // Return existing user but don't reveal
            return existing;
        }
        User user = new User(email, "OWNER", "PENDING_ONBOARDING");
        user.setDemo(false);
        return userRepository.save(user);
    }

    public User registerResident(String email, String pgJoinCode) {
        Pg pg = pgRepository.findByJoinCode(pgJoinCode).orElse(null);
        if (pg == null) {
            throw new IllegalArgumentException("INVALID_JOIN_CODE");
        }
        User existing = userRepository.findByEmail(email).orElse(null);
        if (existing != null) {
            return existing;
        }
        User user = new User(email, "RESIDENT", "PENDING_ALLOCATION");
        user.setPgId(pg.getId());
        user.getPgIds().add(pg.getId());
        user.setDemo(false);
        return userRepository.save(user);
    }

    public User registerCaretaker(String email, String inviteCode) {
        CaretakerInvite invite = findValidInvite(inviteCode);
        if (invite == null) {
            throw new IllegalArgumentException("INVALID_INVITE_CODE");
        }
        User existing = userRepository.findByEmail(email).orElse(null);
        if (existing != null) {
            return existing;
        }
        User user = new User(email, "CARETAKER", "ACTIVE");
        user.setPgId(invite.getPgId());
        user.getPgIds().add(invite.getPgId());
        user.setDemo(false);
        User saved = userRepository.save(user);
        invite.setUsed(true);
        caretakerInviteRepository.save(invite);
        return saved;
    }

    // --- OTP ---

    public void requestOtp(String email) {
        User user = userRepository.findByEmail(email).orElse(null);
        // Always return success to prevent enumeration
        if (user == null) return;

        if (user.getOtpAttempts() >= maxOtpAttempts) {
            // Still return success to prevent enumeration
            return;
        }

        String otp;
        if (demoOtpEnabled) {
            otp = demoOtp;
        } else {
            otp = generateOtp();
        }

        user.setOtpHash(hashOtp(otp));
        user.setOtpExpiresAt(Instant.now().plusSeconds(otpExpiryMinutes * 60));
        user.setOtpAttempts(0);
        userRepository.save(user);

        otpSender.sendOtp(email, otp);
    }

    public OtpVerifyResult verifyOtp(String email, String otp) {
        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null) {
            return new OtpVerifyResult(false, null, null);
        }

        if (user.getOtpExpiresAt() == null || Instant.now().isAfter(user.getOtpExpiresAt())) {
            return new OtpVerifyResult(false, null, null);
        }

        if (user.getOtpAttempts() >= maxOtpAttempts) {
            return new OtpVerifyResult(false, null, null);
        }

        user.setOtpAttempts(user.getOtpAttempts() + 1);

        if (!hashOtp(otp).equals(user.getOtpHash())) {
            userRepository.save(user);
            return new OtpVerifyResult(false, null, null);
        }

        // OTP valid - clear OTP fields
        user.setOtpHash(null);
        user.setOtpExpiresAt(null);
        user.setOtpAttempts(0);
        userRepository.save(user);

        // Generate tokens
        String accessToken = jwtService.generateAccessToken(user.getId(), user.getRole(), user.getPgIds());
        String refreshToken = generateRefreshToken(user.getId());

        return new OtpVerifyResult(true, accessToken, refreshToken);
    }

    // --- Refresh ---

    public RefreshResult refresh(String refreshTokenValue) {
        String hash = hashToken(refreshTokenValue);
        RefreshToken stored = refreshTokenRepository.findByTokenHash(hash).orElse(null);
        if (stored == null) {
            return new RefreshResult(false, null, null);
        }

        if (stored.isUsed()) {
            // Reuse detected - revoke all tokens for user
            refreshTokenRepository.deleteByUserId(stored.getUserId());
            return new RefreshResult(false, null, null);
        }

        if (Instant.now().isAfter(stored.getExpiresAt())) {
            refreshTokenRepository.delete(stored);
            return new RefreshResult(false, null, null);
        }

        User user = userRepository.findById(stored.getUserId()).orElse(null);
        if (user == null) {
            return new RefreshResult(false, null, null);
        }

        // Mark old token as used
        stored.setUsed(true);
        refreshTokenRepository.save(stored);

        // Generate new tokens
        String newAccessToken = jwtService.generateAccessToken(user.getId(), user.getRole(), user.getPgIds());
        String newRefreshToken = generateRefreshToken(user.getId());

        // Link old to new
        stored.setReplacedBy(hashToken(newRefreshToken));
        refreshTokenRepository.save(stored);

        return new RefreshResult(true, newAccessToken, newRefreshToken);
    }

    // --- Logout ---

    public void logout(String refreshTokenValue) {
        if (refreshTokenValue == null) return;
        String hash = hashToken(refreshTokenValue);
        refreshTokenRepository.findByTokenHash(hash).ifPresent(refreshTokenRepository::delete);
    }

    // --- GET /me ---

    public User getMe(String userId) {
        return userRepository.findById(userId).orElse(null);
    }

    // --- Create PG (Owner onboarding) ---

    public Pg createPg(String userId, String pgName) {
        User user = userRepository.findById(userId).orElseThrow();
        if (!"OWNER".equals(user.getRole())) {
            throw new SecurityException("NOT_OWNER");
        }
        String joinCode = generateJoinCode();
        Pg pg = new Pg(pgName, userId, joinCode);
        pg = pgRepository.save(pg);

        user.setPgId(pg.getId());
        user.getPgIds().add(pg.getId());
        user.setStatus("ACTIVE");
        userRepository.save(user);

        return pg;
    }

    // --- Caretaker invite ---

    public String createCaretakerInvite(String ownerUserId, String pgId) {
        User owner = userRepository.findById(ownerUserId).orElseThrow();
        if (!"OWNER".equals(owner.getRole())) {
            throw new SecurityException("NOT_OWNER");
        }
        String code = generateInviteCode();
        String hash = hashToken(code);
        CaretakerInvite invite = new CaretakerInvite(pgId, ownerUserId, hash, Instant.now().plusSeconds(7 * 24 * 3600));
        caretakerInviteRepository.save(invite);
        return code;
    }

    // --- Join code rotation ---

    public String rotateJoinCode(String ownerUserId, String pgId) {
        User owner = userRepository.findById(ownerUserId).orElseThrow();
        if (!"OWNER".equals(owner.getRole())) {
            throw new SecurityException("NOT_OWNER");
        }
        Pg pg = pgRepository.findById(pgId).orElseThrow();
        if (!pg.getOwnerUserId().equals(ownerUserId)) {
            throw new SecurityException("NOT_OWNER");
        }
        String newCode = generateJoinCode();
        pg.setJoinCode(newCode);
        pgRepository.save(pg);
        return newCode;
    }

    // --- Helpers ---

    private CaretakerInvite findValidInvite(String code) {
        String hash = hashToken(code);
        CaretakerInvite invite = caretakerInviteRepository.findByInviteCodeHash(hash).orElse(null);
        if (invite == null || invite.isUsed() || Instant.now().isAfter(invite.getExpiresAt())) {
            return null;
        }
        return invite;
    }

    private String generateOtp() {
        return String.format("%06d", new SecureRandom().nextInt(999999));
    }

    private String hashOtp(String otp) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(otp.getBytes());
            return HexFormat.of().formatHex(hash);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private String generateRefreshToken(String userId) {
        String token = UUID.randomUUID().toString() + "-" + UUID.randomUUID().toString();
        String hash = hashToken(token);
        RefreshToken rt = new RefreshToken(userId, hash, Instant.now().plusSeconds(refreshTokenDays * 24 * 3600));
        refreshTokenRepository.save(rt);
        return token;
    }

    private String hashToken(String token) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(token.getBytes());
            return HexFormat.of().formatHex(hash);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private String generateJoinCode() {
        return "PG-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private String generateInviteCode() {
        return "INV-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();
    }

    // --- Result records ---

    public record OtpVerifyResult(boolean success, String accessToken, String refreshToken) {}
    public record RefreshResult(boolean success, String accessToken, String refreshToken) {}
}
