package com.contractguard.auth;

import com.contractguard.organization.OrganizationMemberRepository;
import com.contractguard.users.UserAccount;
import com.contractguard.users.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;
import java.time.Instant;
import org.mockito.ArgumentCaptor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class AuthServiceTest {
    private UserRepository users;
    private OrganizationMemberRepository members;
    private RefreshSessionRepository sessions;
    private AuthService service;

    @BeforeEach
    void setUp() {
        users = mock(UserRepository.class);
        members = mock(OrganizationMemberRepository.class);
        sessions = mock(RefreshSessionRepository.class);
        service = new AuthService(users, members, sessions, new BCryptPasswordEncoder(4),
                new JwtTokenService("MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=", "contractguard", 900), 7);
    }

    @Test
    void registrationRejectsMismatchedPasswordsBeforeWriting() {
        var request = new AuthDtos.RegisterRequest("Ada Lovelace", "ada@example.com", "VeryLongPassword123", "OtherLongPassword123");

        assertThatThrownBy(() -> service.register(request))
                .hasMessage("Password confirmation does not match");
        verifyNoInteractions(users);
    }

    @Test
    void registrationNormalizesEmailAndStoresOnlyPasswordHash() {
        when(users.existsByEmail("ada@example.com")).thenReturn(false);
        when(users.saveAndFlush(any(UserAccount.class))).thenAnswer(invocation -> invocation.getArgument(0));
        var request = new AuthDtos.RegisterRequest(" Ada Lovelace ", " ADA@EXAMPLE.COM ", "VeryLongPassword123", "VeryLongPassword123");

        service.register(request);

        verify(users).saveAndFlush(argThat(user -> user.getEmail().equals("ada@example.com")
                && user.getFullName().equals("Ada Lovelace")
                && !user.getPasswordHash().equals("VeryLongPassword123")));
    }

    @Test
    void loginUsesOneGenericErrorForUnknownEmailAndWrongPassword() {
        when(users.findByEmail("ada@example.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.login(new AuthDtos.LoginRequest("ada@example.com", "WrongPassword123")))
                .hasMessage("Email or password is incorrect");
    }

    @Test
    void successfulLoginIssuesShortLivedAccessJwtAndStoresRefreshTokenHash() {
        var encoder = new BCryptPasswordEncoder(4);
        UserAccount user = mock(UserAccount.class);
        when(user.getId()).thenReturn(7L);
        when(user.getFullName()).thenReturn("Ada Lovelace");
        when(user.getEmail()).thenReturn("ada@example.com");
        when(user.getPasswordHash()).thenReturn(encoder.encode("VeryLongPassword123"));
        when(user.isEnabled()).thenReturn(true);
        when(users.findByEmail("ada@example.com")).thenReturn(Optional.of(user));
        when(members.findByUserIdOrderByCreatedAt(7L)).thenReturn(java.util.List.of());

        AuthService.IssuedSession result = service.login(new AuthDtos.LoginRequest("ADA@example.com", "VeryLongPassword123"));

        assertThat(result.response().accessToken()).startsWith("eyJ");
        assertThat(result.response().expiresIn()).isEqualTo(900);
        assertThat(result.response().user().organizations()).isEmpty();
        assertThat(result.refreshToken()).hasSizeGreaterThan(30);
        verify(sessions).save(argThat(session -> session.getUser() == user
                && session.getTokenHash().length() == 64
                && !session.getTokenHash().equals(result.refreshToken())));
    }

    @Test
    void refreshRotatesOpaqueTokenAndRevokesActiveSessionsOnReplay() {
        var encoder = new BCryptPasswordEncoder(4);
        UserAccount user = mock(UserAccount.class);
        when(user.getId()).thenReturn(7L);
        when(user.getFullName()).thenReturn("Ada Lovelace");
        when(user.getEmail()).thenReturn("ada@example.com");
        when(user.getPasswordHash()).thenReturn(encoder.encode("VeryLongPassword123"));
        when(user.isEnabled()).thenReturn(true);
        when(users.findByEmail("ada@example.com")).thenReturn(Optional.of(user));
        when(members.findByUserIdOrderByCreatedAt(7L)).thenReturn(java.util.List.of());
        when(sessions.save(any(RefreshSession.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AuthService.IssuedSession initial = service.login(new AuthDtos.LoginRequest("ada@example.com", "VeryLongPassword123"));
        ArgumentCaptor<RefreshSession> sessionsCaptor = ArgumentCaptor.forClass(RefreshSession.class);
        verify(sessions).save(sessionsCaptor.capture());
        RefreshSession original = sessionsCaptor.getValue();
        when(sessions.findForUpdateByTokenHash(original.getTokenHash())).thenReturn(Optional.of(original));

        AuthService.IssuedSession rotated = service.refresh(initial.refreshToken());

        assertThat(rotated.refreshToken()).isNotEqualTo(initial.refreshToken());
        assertThat(original.getRevokedAt()).isNotNull();
        verify(sessions, times(2)).save(any(RefreshSession.class));

        assertThatThrownBy(() -> service.refresh(initial.refreshToken()))
                .hasMessage("The refresh session is invalid or expired");
        verify(sessions).revokeAllActiveByUserId(eq(7L), any(Instant.class));
    }
}
