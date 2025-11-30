package com.eat_and_work.auth_service.service;

import com.eat_and_work.auth_service.dto.request.LoginRequest;
import com.eat_and_work.auth_service.dto.request.RegisterRequest;
import com.eat_and_work.auth_service.dto.request.ResetPasswordRequest;
import com.eat_and_work.auth_service.dto.request.VerifyEmailRequest;
import com.eat_and_work.auth_service.dto.response.AuthResponse;
import com.eat_and_work.auth_service.enitity.User;
import com.eat_and_work.auth_service.event.UserEventPublisher;
import com.eat_and_work.auth_service.repository.UserRepository;
import com.eat_and_work.auth_service.util.EmailVerificationUtil;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import jakarta.mail.internet.MimeMessage;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthServiceImpl implements AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthServiceImpl.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RedisTemplate<String, String> redisTemplate;
    private final AuthenticationManager authenticationManager;
    private final EmailVerificationUtil emailVerificationUtil;
    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    private final UserEventPublisher userEventPublisher;
    
    // In-memory OTP storage for testing without Redis
    private final Map<String, String> otpStorage = new ConcurrentHashMap<>();

    private void sendHtmlEmail(String to, String subject, String template, Context context) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(to);
            helper.setSubject(subject);
            String html = templateEngine.process("email/" + template, context);
            helper.setText(html, true);
            mailSender.send(message);
            log.info("Email sent to {}", to);
        } catch (Exception e) {
            log.error("Failed to send email to {}", to, e);
        }
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email())
                .or(() -> userRepository.findByMobile(request.email()))
                .filter(User::isActive)
                .orElseThrow(() -> new RuntimeException("Invalid credentials"));

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(user.getEmail(), request.password())
        );

        String access = jwtService.generateAccessToken(user);
        String refresh = jwtService.generateRefreshToken(user);

        // Redis disabled for now
        // redisTemplate.opsForValue().set("refresh_token:" + user.getId(), refresh, Duration.ofDays(30));

        return new AuthResponse(access, refresh, user.getId(), user.getFullName(),
                user.getEmail(), user.getRole().name(), user.getTenantId(), user.getAvatarUrl());
    }

    @Override
    public AuthResponse register(RegisterRequest request) {
        log.info("Received registration request: {}", request);
        if (userRepository.existsByEmail(request.email())) {
            throw new RuntimeException("Email already registered");
        }


        User user = User.builder()
                .fullName(request.fullName())
                .email(request.email())
                .mobile(request.mobile())
                .passwordHash(passwordEncoder.encode(request.password()))
                .tenantId(request.tenantId())
                .role(request.tenantId() == null ? User.Role.SUPER_ADMIN : User.Role.USER)
                .avatarUrl("https://rsriachoteshwaraelectricals.github.io/images/default-avatar.png")
                .isActive(true)
                .isEmailVerified(false)
                .createdAt(LocalDateTime.now())
                .build();

        user = userRepository.save(user);

        if (request.tenantId() != null && userRepository.countByTenantId(request.tenantId()) == 1) {
            user.setRole(User.Role.ADMIN);
            userRepository.save(user);
        }

        // Temporarily disabled - email/Redis not configured
        // sendVerificationEmail(user.getEmail());
        // userEventPublisher.publishUserRegistered(user);

        String access = jwtService.generateAccessToken(user);
        String refresh = jwtService.generateRefreshToken(user);
        
        // Redis disabled for now
        // redisTemplate.opsForValue().set("refresh_token:" + user.getId(), refresh, Duration.ofDays(30));
        
        return new AuthResponse(access, refresh, user.getId(), user.getFullName(),
                user.getEmail(), user.getRole().name(), user.getTenantId(), user.getAvatarUrl());
    }

    @Override
    public void sendVerificationEmail(String email) {
        User user = userRepository.findByEmail(email).orElseThrow();

        if (user.isEmailVerified()) return;

        String otp = emailVerificationUtil.generateOtp();
        // Store in memory instead of Redis
        otpStorage.put("email_otp:" + email, otp);
        
        // Log OTP instead of sending email
        log.info("Generated Verification OTP for {}: {}", email, otp);
        
        // Redis/Email disabled
        // redisTemplate.opsForValue().set("email_otp:" + email, otp, Duration.ofMinutes(10));
        // sendHtmlEmail(email, "Your CoWork Verification Code", "verify-email.html", ctx);
    }

    @Override
    public AuthResponse verifyEmail(VerifyEmailRequest request) {
        // Get from memory instead of Redis
        String stored = otpStorage.get("email_otp:" + request.email());
        
        if (stored == null || !stored.equals(request.otp())) {
            throw new RuntimeException("Invalid or expired OTP");
        }

        User user = userRepository.findByEmail(request.email()).orElseThrow();
        user.setEmailVerified(true);
        userRepository.save(user);
        
        // Remove from memory
        otpStorage.remove("email_otp:" + request.email());

        String access = jwtService.generateAccessToken(user);
        String refresh = jwtService.generateRefreshToken(user);
        
        // Redis disabled
        // redisTemplate.opsForValue().set("refresh_token:" + user.getId(), refresh, Duration.ofDays(30));

        userEventPublisher.publishEmailVerified(user);
        return new AuthResponse(access, refresh, user.getId(), user.getFullName(),
                user.getEmail(), user.getRole().name(), user.getTenantId(), user.getAvatarUrl());
    }

    @Override
    public void sendPasswordResetOtp(String email) {
        User user = userRepository.findByEmail(email).orElseThrow();

        String otp = emailVerificationUtil.generateOtp();
        
        // Store in memory instead of Redis
        otpStorage.put("password_reset_otp:" + email, otp);
        
        // Log OTP instead of sending email
        log.info("Generated Password Reset OTP for {}: {}", email, otp);

        // Redis/Email disabled
        // redisTemplate.opsForValue().set("password_reset_otp:" + email, otp, Duration.ofMinutes(15));
        // sendHtmlEmail(email, "Reset Your CoWork Password", "password-reset.html", ctx);
    }

    @Override
    public AuthResponse resetPassword(ResetPasswordRequest request) {
        // Get from memory instead of Redis
        String stored = otpStorage.get("password_reset_otp:" + request.email());
        
        if (stored == null || !stored.equals(request.otp())) {
            throw new RuntimeException("Invalid or expired reset code");
        }

        User user = userRepository.findByEmail(request.email()).orElseThrow();
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
        
        // Remove from memory
        otpStorage.remove("password_reset_otp:" + request.email());

        String access = jwtService.generateAccessToken(user);
        String refresh = jwtService.generateRefreshToken(user);
        
        // Redis disabled
        // redisTemplate.opsForValue().set("refresh_token:" + user.getId(), refresh, Duration.ofDays(30));
        
        userEventPublisher.publishPasswordReset(user);
        return new AuthResponse(access, refresh, user.getId(), user.getFullName(),
                user.getEmail(), user.getRole().name(), user.getTenantId(), user.getAvatarUrl());
    }
}