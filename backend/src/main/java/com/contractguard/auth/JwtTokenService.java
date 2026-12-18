package com.contractguard.auth;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.time.Instant;
import java.util.Base64;

@Service
public class JwtTokenService {
    private final JwtEncoder encoder;
    private final String issuer;
    private final long accessTokenSeconds;

    public JwtTokenService(@Value("${app.auth.jwt-secret}") String secret,
                           @Value("${app.auth.issuer}") String issuer,
                           @Value("${app.auth.access-token-seconds}") long accessTokenSeconds) {
        byte[] keyBytes;
        try {
            keyBytes = Base64.getDecoder().decode(secret);
        } catch (IllegalArgumentException ex) {
            throw new IllegalStateException("JWT_SECRET must be a Base64-encoded key", ex);
        }
        if (keyBytes.length < 32) throw new IllegalStateException("JWT_SECRET must decode to at least 32 bytes");
        SecretKey key = new SecretKeySpec(keyBytes, "HmacSHA256");
        this.encoder = new org.springframework.security.oauth2.jwt.NimbusJwtEncoder(
                new ImmutableSecret<>(key));
        this.issuer = issuer;
        this.accessTokenSeconds = accessTokenSeconds;
    }

    public String createAccessToken(Long userId) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .subject(userId.toString())
                .issuedAt(now)
                .expiresAt(now.plusSeconds(accessTokenSeconds))
                .claim("token_use", "access")
                .build();
        return encoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
    }

    public long getAccessTokenSeconds() { return accessTokenSeconds; }
}
