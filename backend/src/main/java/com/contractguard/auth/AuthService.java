package com.contractguard.auth;

import com.contractguard.common.exception.ApiException;
import com.contractguard.organization.OrganizationMember;
import com.contractguard.organization.OrganizationMemberRepository;
import com.contractguard.users.UserAccount;
import com.contractguard.users.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;

import static com.contractguard.auth.AuthDtos.*;

@Service
public class AuthService {
    private static final SecureRandom RANDOM = new SecureRandom();
    private final UserRepository users;
    private final OrganizationMemberRepository members;
    private final RefreshSessionRepository sessions;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenService jwtTokenService;
    private final long refreshTokenDays;

    public AuthService(UserRepository users, OrganizationMemberRepository members,
                       RefreshSessionRepository sessions, PasswordEncoder passwordEncoder,
                       JwtTokenService jwtTokenService,
                       @Value("${app.auth.refresh-token-days}") long refreshTokenDays) {
        this.users = users;
        this.members = members;
        this.sessions = sessions;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenService = jwtTokenService;
        this.refreshTokenDays = refreshTokenDays;
    }

    @Transactional
    public UserCreatedDto register(RegisterRequest request) {
        if (!request.password().equals(request.passwordConfirmation())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "PASSWORD_MISMATCH", "Password confirmation does not match");
        }
        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "PASSWORD_TOO_LONG", "Password must be at most 72 UTF-8 bytes");
        }
        String email = normalizeEmail(request.email());
        if (users.existsByEmail(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "EMAIL_ALREADY_EXISTS", "An account with this email already exists");
        }
        UserAccount user = new UserAccount(request.fullName().trim(), email, passwordEncoder.encode(request.password()));
        try {
            users.saveAndFlush(user);
        } catch (DataIntegrityViolationException ex) {
            throw new ApiException(HttpStatus.CONFLICT, "EMAIL_ALREADY_EXISTS", "An account with this email already exists");
        }
        return new UserCreatedDto(user.getId(), user.getFullName(), user.getEmail(), user.getCreatedAt());
    }

    @Transactional
    public IssuedSession login(LoginRequest request) {
        String email = normalizeEmail(request.email());
        UserAccount user = users.findByEmail(email).orElse(null);
        if (user == null || !user.isEnabled() || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS", "Email or password is incorrect");
        }
        String refreshToken = newRefreshToken();
        sessions.save(new RefreshSession(user, hash(refreshToken), Instant.now().plus(refreshTokenDays, ChronoUnit.DAYS)));
        return issuedSession(user, refreshToken);
    }

    @Transactional(noRollbackFor = ApiException.class)
    public IssuedSession refresh(String rawRefreshToken) {
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) throw invalidSession();
        Instant now = Instant.now();
        RefreshSession old = sessions.findForUpdateByTokenHash(hash(rawRefreshToken)).orElseThrow(AuthService::invalidSession);
        if (!old.isActiveAt(now)) {
            if (old.getRevokedAt() != null) sessions.revokeAllActiveByUserId(old.getUser().getId(), now);
            throw invalidSession();
        }
        if (!old.getUser().isEnabled()) throw invalidSession();

        String nextToken = newRefreshToken();
        String nextHash = hash(nextToken);
        old.revoke(now, nextHash);
        sessions.save(new RefreshSession(old.getUser(), nextHash, now.plus(refreshTokenDays, ChronoUnit.DAYS)));
        return issuedSession(old.getUser(), nextToken);
    }

    @Transactional
    public void logout(String rawRefreshToken) {
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) return;
        sessions.findForUpdateByTokenHash(hash(rawRefreshToken)).ifPresent(session -> {
            if (session.getRevokedAt() == null) session.revoke(Instant.now(), null);
        });
    }

    @Transactional(readOnly = true)
    public UserProfileDto profile(Long userId) {
        UserAccount user = users.findById(userId).orElseThrow(() -> invalidSession());
        return profileOf(user);
    }

    private IssuedSession issuedSession(UserAccount user, String refreshToken) {
        return new IssuedSession(new AuthSessionDto(jwtTokenService.createAccessToken(user.getId()),
                jwtTokenService.getAccessTokenSeconds(), profileOf(user)), refreshToken);
    }

    private UserProfileDto profileOf(UserAccount user) {
        List<OrganizationMembershipDto> memberships = members.findByUserIdOrderByCreatedAt(user.getId()).stream()
                .map(m -> new OrganizationMembershipDto(m.getOrganization().getId(), m.getOrganization().getName(), m.getRole()))
                .toList();
        return new UserProfileDto(user.getId(), user.getFullName(), user.getEmail(), memberships);
    }

    private static String normalizeEmail(String email) { return email.trim().toLowerCase(Locale.ROOT); }
    private static String newRefreshToken() {
        byte[] bytes = new byte[32]; RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
    private static String hash(String token) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException ex) { throw new IllegalStateException("SHA-256 is unavailable", ex); }
    }
    private static ApiException invalidSession() {
        return new ApiException(HttpStatus.UNAUTHORIZED, "INVALID_SESSION", "The refresh session is invalid or expired");
    }

    public record IssuedSession(AuthSessionDto response, String refreshToken) { }
}
