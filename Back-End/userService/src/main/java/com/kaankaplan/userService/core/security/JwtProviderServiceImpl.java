package com.kaankaplan.userService.core.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Date;

@Slf4j
@Service
@RequiredArgsConstructor
public class JwtProviderServiceImpl implements JwtProviderService {

    @Value("${jwt.secret.key}")
    private String key;

    @Override
    public String generateToken(Authentication authentication) {
        LocalDate expirationDate = LocalDate.now().plusWeeks(2);

        log.info("Generating JWT token for user={} with expiration={}",
                authentication.getName(), expirationDate);

        String token = Jwts.builder()
                .claim("authorities", authentication.getAuthorities())
                .setSubject(authentication.getName())
                .setIssuedAt(new Date())
                .setExpiration(java.sql.Date.valueOf(expirationDate))
                .signWith(Keys.hmacShaKeyFor(key.getBytes()))
                .compact();

        log.debug("Generated JWT token for user={}: {}", authentication.getName(), token);

        return token;
    }
}
