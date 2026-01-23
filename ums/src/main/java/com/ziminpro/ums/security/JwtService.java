package com.ziminpro.ums.security;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import com.ziminpro.ums.dtos.Roles;
import com.ziminpro.ums.dtos.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.ttl:60}")
    private long jwtTtlMinutes;

    public String generateToken(User user) {
        try {
            Instant now = Instant.now();
            Instant expiresAt = now.plus(jwtTtlMinutes, ChronoUnit.MINUTES);

            JWTClaimsSet claims = new JWTClaimsSet.Builder()
                    .issuer("ums")
                    .subject(user.getId().toString())
                    .issueTime(Date.from(now))
                    .expirationTime(Date.from(expiresAt))
                    .jwtID(UUID.randomUUID().toString())
                    .claim("name", user.getName())
                    .claim("email", user.getEmail())
                    .claim("roles", user.getRoles())
                    .build();

            JWSHeader header = new JWSHeader.Builder(JWSAlgorithm.HS256).build();
            SignedJWT signedJWT = new SignedJWT(header, claims);

            if (secret.length() < 32) {
                throw new IllegalArgumentException("JWT secret должен быть не менее 32 символов. Текущая длина: " + secret.length());
            }

            MACSigner signer = new MACSigner(secret.getBytes(StandardCharsets.UTF_8));
            signedJWT.sign(signer);

            return signedJWT.serialize();

        } catch (Exception e) {
            throw new RuntimeException("Failed to generate JWT token", e);
        }
    }

    public User parse(String token) {
        try {
            SignedJWT signedJWT = SignedJWT.parse(token);

            if (!signedJWT.verify(new MACVerifier(secret.getBytes(StandardCharsets.UTF_8)))) {
                throw new RuntimeException("Invalid JWT signature");
            }

            var claims = signedJWT.getJWTClaimsSet();

            User user = new User();
            user.setId(UUID.fromString(claims.getSubject()));
            user.setName(claims.getStringClaim("name"));
            user.setEmail(claims.getStringClaim("email"));
            Object rolesClaim = claims.getClaim("roles");
            List<Roles> roles = new ArrayList<>();

            if (rolesClaim != null) {
                ObjectMapper mapper = new ObjectMapper();
                String json = mapper.writeValueAsString(rolesClaim);
                roles = mapper.readValue(json, new TypeReference<List<Roles>>() {});
            }

            user.setRoles(roles);

            return user;

        } catch (ParseException e) {
            throw new RuntimeException("Invalid JWT token", e);
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse JWT token", e);
        }
    }
}
