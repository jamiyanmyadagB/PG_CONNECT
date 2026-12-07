package com.pgconnect.api.notice.controller;

import com.pgconnect.api.auth.model.User;
import com.pgconnect.api.auth.repository.UserRepository;
import com.pgconnect.api.auth.service.JwtService;
import com.pgconnect.api.notice.model.Notice;
import com.pgconnect.api.notice.repository.NoticeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/notices")
public class NoticeController {

    private final JwtService jwtService;
    private final NoticeRepository noticeRepository;
    private final UserRepository userRepository;

    public NoticeController(JwtService jwtService, NoticeRepository noticeRepository, UserRepository userRepository) {
        this.jwtService = jwtService;
        this.noticeRepository = noticeRepository;
        this.userRepository = userRepository;
    }

    private String getUserId(String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        return jwtService.parseAccessToken(token).getSubject();
    }

    @PostMapping
    public ResponseEntity<?> createNotice(@RequestHeader("Authorization") String authHeader,
                                         @RequestBody Map<String, Object> body) {
        try {
            String userId = getUserId(authHeader);
            User user = userRepository.findById(userId).orElseThrow();
            String pgId = user.getPgId();
            String title = String.valueOf(body.getOrDefault("title", ""));
            String noticeBody = String.valueOf(body.getOrDefault("body", ""));
            String type = String.valueOf(body.getOrDefault("type", "announcement"));
            String audience = String.valueOf(body.getOrDefault("audience", "all"));
            Notice notice = new Notice(pgId, title, noticeBody, type, userId, audience);
            noticeRepository.save(notice);
            return ResponseEntity.status(HttpStatus.CREATED).body(notice);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                Map.of("error", Map.of("code", "BAD_REQUEST", "message", e.getMessage()))
            );
        }
    }

    @GetMapping
    public ResponseEntity<?> getNotices(@RequestHeader("Authorization") String authHeader) {
        try {
            String userId = getUserId(authHeader);
            User user = userRepository.findById(userId).orElseThrow();
            String pgId = user.getPgId();
            List<Notice> notices = noticeRepository.findByPgId(pgId);
            return ResponseEntity.ok(notices);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                Map.of("error", Map.of("code", "UNAUTHORIZED", "message", e.getMessage()))
            );
        }
    }
}