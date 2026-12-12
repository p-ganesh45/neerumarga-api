
package com.neerumarga.neerumarga_api.service;

import com.neerumarga.neerumarga_api.dto.RegisterRequest;
import com.neerumarga.neerumarga_api.dto.LoginRequest;
import com.neerumarga.neerumarga_api.entity.User;
import com.neerumarga.neerumarga_api.entity.PasswordResetToken;
import com.neerumarga.neerumarga_api.repository.UserRepository;
import com.neerumarga.neerumarga_api.repository.PasswordResetTokenRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository resetTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JavaMailSender mailSender;

    private final SecureRandom secureRandom = new SecureRandom();

    @Value("${app.mail.from}")
    private String mailFrom;

    @Value("${app.frontend.url}")
    private String frontendUrl;

    public AuthService(
            UserRepository userRepository,
            PasswordResetTokenRepository resetTokenRepository,
            PasswordEncoder passwordEncoder,
            JavaMailSender mailSender) {

        this.userRepository = userRepository;
        this.resetTokenRepository = resetTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.mailSender = mailSender;
    }

    // USER REGISTRATION
    public User register(RegisterRequest request) {

        String email = request.getEmail().trim().toLowerCase();

        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email already registered"
            );
        }

        User user = new User();

        user.setFullName(request.getFullName().trim());
        user.setEmail(email);
        user.setPassword(
                passwordEncoder.encode(request.getPassword())
        );
        user.setPhone(request.getPhone().trim());
        user.setRole("FARMER");

        return userRepository.save(user);
    }

    // USER LOGIN
    public User login(LoginRequest request) {

        String email = request.getEmail().trim().toLowerCase();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Invalid email or password"
                ));

        if (!passwordEncoder.matches(
                request.getPassword(),
                user.getPassword())) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid email or password"
            );
        }

        return user;
    }

    // CHANGE PASSWORD
    public void changePassword(
            String email,
            String currentPassword,
            String newPassword) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));

        if (!passwordEncoder.matches(
                currentPassword,
                user.getPassword())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Current password is incorrect"
            );
        }

        user.setPassword(
                passwordEncoder.encode(newPassword)
        );

        userRepository.save(user);

        // Invalidate any outstanding reset token.
        resetTokenRepository.deleteByUser(user);
    }

    // FORGOT PASSWORD
    @Transactional
    public void requestPasswordReset(String email) {

        String normalizedEmail = email.trim().toLowerCase();

        // Do not reveal whether an account exists.
        User user = userRepository.findByEmail(normalizedEmail)
                .orElse(null);

        if (user == null) {
            return;
        }

        // Generate a cryptographically secure random token.
        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);

        String rawToken = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

        // Store only the SHA-256 hash.
        String tokenHash = hashToken(rawToken);

        // Reuse the existing reset-token record if present.
        PasswordResetToken resetToken =
                resetTokenRepository.findByUser(user)
                        .orElseGet(PasswordResetToken::new);

        resetToken.setUser(user);
        resetToken.setTokenHash(tokenHash);
        resetToken.setExpiresAt(
                LocalDateTime.now().plusMinutes(15)
        );

        resetTokenRepository.saveAndFlush(resetToken);

        // Build the reset link.
        String resetLink = frontendUrl
                + "/reset-password?token="
                + rawToken;

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(mailFrom);
        message.setTo(user.getEmail());
        message.setSubject("NeeruMarga AI - Password Reset");

        message.setText(
                "Hello " + user.getFullName() + ",\n\n"
                        + "We received a request to reset your NeeruMarga AI password.\n\n"
                        + "Click the link below to create a new password:\n\n"
                        + resetLink + "\n\n"
                        + "This link expires in 15 minutes and can only be used once.\n\n"
                        + "If you did not request this password reset, please ignore this email.\n\n"
                        + "Regards,\n"
                        + "NeeruMarga AI\n"
                        + "NULL POINTERS Team"
        );

        try {
            mailSender.send(message);
        } catch (MailException ex) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Unable to send password reset email. Please try again later."
            );
        }
    }

    // RESET PASSWORD
    @Transactional
    public void resetPassword(
            String rawToken,
            String newPassword) {

        String tokenHash = hashToken(rawToken);

        PasswordResetToken resetToken =
                resetTokenRepository.findByTokenHash(tokenHash)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.BAD_REQUEST,
                                "Invalid or expired password reset link"
                        ));

        if (resetToken.getExpiresAt().isBefore(LocalDateTime.now())) {

            resetTokenRepository.delete(resetToken);

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid or expired password reset link"
            );
        }

        User user = resetToken.getUser();

        user.setPassword(
                passwordEncoder.encode(newPassword)
        );

        userRepository.save(user);

        // A reset token can be used only once.
        resetTokenRepository.delete(resetToken);
    }

    // SHA-256 TOKEN HASHING
    private String hashToken(String token) {

        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(
                    "SHA-256 algorithm is unavailable",
                    ex
            );
        }
    }
}
