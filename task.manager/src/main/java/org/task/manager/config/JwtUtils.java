package org.task.manager.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Component
public class JwtUtils {

    @Value("${app.jwt-secret}")
    private String jwtSecret;

    @Value("${app.jwt-expiration-ms}")
    private long jwtExpirationMs;

    public String extractUsername(String token){
            return extractClaim(token, Claims::getSubject);
            /*
                Claims::getSubject is a method reference that fetches the sub field from the JWT payload.

                Ex.
                {
                  "sub": "username",  // Username (subject)
                  "iat": 1712345678,          // Issued-at timestamp
                  "exp": 1712359278,          // Expiration time
                }
             */
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSignInKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();

        /*
            ** parseSignedClaims(token) **

            Decodes the token and checks:
            --> Is the signature valid? (Prevents fake tokens)
            --> Is the token expired? (Checks the exp claim)
            --> Is the structure correct? (Valid JSON format)
         */

    }


    public Duration getRemainingValidity(String token) {
        Instant expiration = extractExpiration(token);
        Instant now = Instant.now();
        return Duration.between(now, expiration);
    }

    private boolean isTokenExpired(String token) {
        return extractExpiration(token).isBefore(Instant.now());
    }

    public Instant extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration).toInstant();
    }
    public boolean isTokenValid(String token, UserDetails userDetails){

        if(userDetails.getUsername().equals(extractUsername(token)) && !isTokenExpired(token))
        {
            return true;
        }
        return false;
    }

    public String generateToken(UserDetails userDetails) {
        return generateToken(new HashMap<>(), userDetails);
    }

    public String generateToken(Map<String, Object> extraClaims, UserDetails userDetails) {
        return buildToken(extraClaims, userDetails, jwtExpirationMs);
    }



    public String buildToken(Map<String, Object> extraClaims,
                             UserDetails userDetails,
                             long expiration) {
        return Jwts.builder()
                .setClaims(extraClaims)
                .setSubject(userDetails.getUsername())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSignInKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    private SecretKey getSignInKey() {
        byte[] keyBytes = Decoders.BASE64.decode(jwtSecret);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
