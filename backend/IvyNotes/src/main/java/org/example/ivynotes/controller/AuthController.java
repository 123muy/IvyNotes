package org.example.ivynotes.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.ivynotes.aop.RateLimit;
import org.example.ivynotes.common.Result;
import org.example.ivynotes.dto.LoginParams;
import org.example.ivynotes.dto.RegisterParams;
import org.example.ivynotes.security.JwtUtils;
import org.example.ivynotes.service.AuthService;
import org.example.ivynotes.vo.LoginVO;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.concurrent.TimeUnit;

@Slf4j
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final JwtUtils jwtUtils;
    private final StringRedisTemplate stringRedisTemplate;

    public AuthController(AuthService authService, JwtUtils jwtUtils,
                          StringRedisTemplate stringRedisTemplate) {
        this.authService = authService;
        this.jwtUtils = jwtUtils;
        this.stringRedisTemplate = stringRedisTemplate;
    }

    @RateLimit(maxCount = 5, seconds = 60, key = "login")
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginParams params) {
        return Result.ok(authService.login(params));
    }

    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody RegisterParams params) {
        authService.register(params);
        return Result.ok();
    }

    @PostMapping("/logout")
    public Result<Void> logout(HttpServletRequest request) {
        String token = extractToken(request);
        if (StringUtils.hasText(token) && jwtUtils.validateToken(token)) {
            Date expiration = jwtUtils.getExpirationFromToken(token);
            long ttl = expiration.getTime() - System.currentTimeMillis();
            if (ttl > 0) {
                stringRedisTemplate.opsForValue().set(
                        "jwt:blacklist:" + token, "1", ttl, TimeUnit.MILLISECONDS);
                log.info("Token已加入黑名单, 剩余有效期: {}ms", ttl);
            }
        }
        return Result.ok();
    }

    private String extractToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}