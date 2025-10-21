package com.springtutorial.simpleAuth.service;


import java.time.Instant;
import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

@Service
public class TokenServiceImpl implements TokenService {

    private final JwtEncoder encoder;
    private final Duration accessTtl;
    private final String issuer;

    public TokenServiceImpl(
            JwtEncoder encoder,
            @Value("${security.jwt.access-ttl}") Duration accessTtl,
            @Value("${security.jwt.issuer}") String issuer) {
        this.encoder = encoder;
        this.accessTtl = accessTtl;
        this.issuer = issuer;
    }

    public String generateAccessToken(Authentication auth) {
        Instant now = Instant.now();
        List<String> roles = auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(r -> r != null && !r.isBlank())
                .map(r -> r.startsWith("ROLE_") ? r.substring(5) : r)
                .toList();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .issuedAt(now)
                .expiresAt(now.plus(accessTtl))
                .subject(auth.getName())
                .claim("roles", roles)
                .build();
        var header = JwsHeader.with(MacAlgorithm.HS256)
                .build();

        return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}
