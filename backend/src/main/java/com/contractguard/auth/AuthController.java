package com.contractguard.auth;

import com.contractguard.common.exception.ApiException;
import com.contractguard.common.response.ApiResponse;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import java.time.Duration;

import static com.contractguard.auth.AuthDtos.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private static final String COOKIE_NAME = "cg_refresh";
    private static final String REFRESH_PATH = "/api/v1/auth";
    private final AuthService authService;
    private final boolean cookieSecure;
    private final long refreshTokenDays;

    public AuthController(AuthService authService,
                          @Value("${app.auth.refresh-cookie-secure}") boolean cookieSecure,
                          @Value("${app.auth.refresh-token-days}") long refreshTokenDays) {
        this.authService = authService; this.cookieSecure = cookieSecure; this.refreshTokenDays = refreshTokenDays;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserCreatedDto>> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Account created successfully", authService.register(request)));
    }

    @PostMapping("/login")
    public ApiResponse<AuthSessionDto> login(@Valid @RequestBody LoginRequest request, HttpServletResponse response) {
        AuthService.IssuedSession issued = authService.login(request);
        setRefreshCookie(response, issued.refreshToken());
        return ApiResponse.success("Signed in successfully", issued.response());
    }

    @PostMapping("/refresh")
    public ApiResponse<AuthSessionDto> refresh(@CookieValue(value = COOKIE_NAME, required = false) String refreshToken,
                                                @RequestHeader(value = "X-ContractGuard-Refresh", required = false) String intent,
                                                HttpServletResponse response) {
        requireRefreshIntent(intent);
        AuthService.IssuedSession issued = authService.refresh(refreshToken);
        setRefreshCookie(response, issued.refreshToken());
        return ApiResponse.success("Session refreshed", issued.response());
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@CookieValue(value = COOKIE_NAME, required = false) String refreshToken,
                                       @RequestHeader(value = "X-ContractGuard-Refresh", required = false) String intent,
                                       HttpServletResponse response) {
        requireRefreshIntent(intent);
        authService.logout(refreshToken);
        response.addHeader(HttpHeaders.SET_COOKIE, ResponseCookie.from(COOKIE_NAME, "")
                .httpOnly(true).secure(cookieSecure).sameSite("Strict").path(REFRESH_PATH).maxAge(Duration.ZERO).build().toString());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    public ApiResponse<UserProfileDto> me(@AuthenticationPrincipal Jwt jwt) {
        return ApiResponse.success("Current user loaded", authService.profile(Long.valueOf(jwt.getSubject())));
    }

    private void setRefreshCookie(HttpServletResponse response, String token) {
        response.addHeader(HttpHeaders.SET_COOKIE, ResponseCookie.from(COOKIE_NAME, token)
                .httpOnly(true).secure(cookieSecure).sameSite("Strict").path(REFRESH_PATH)
                .maxAge(Duration.ofDays(refreshTokenDays)).build().toString());
    }

    private void requireRefreshIntent(String intent) {
        if (!"1".equals(intent)) throw new ApiException(HttpStatus.BAD_REQUEST, "REFRESH_INTENT_REQUIRED",
                "Refresh and logout requests must include the refresh intent header");
    }
}
