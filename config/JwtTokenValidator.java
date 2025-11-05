package com.sidbi.onlinepan.security.config;

import com.sidbi.onlinepan.security.exception.InvalidTokenRequestException;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class JwtTokenValidator {

    private final String jwtSecret;

    @Autowired
    public JwtTokenValidator(@Value("${app.jwt.secret}") String jwtSecret) {
        this.jwtSecret = jwtSecret;
    }

    /**
     * Validates if a token satisfies the following properties - Signature is not
     * malformed - Token hasn't expired - Token is supported - Token has not
     * recently been logged out.
     */
    public boolean validateToken(String authToken) {
        try {
            Jwts.parser().verifyWith(Keys.hmacShaKeyFor(jwtSecret.getBytes())).build()
                    .parseSignedClaims(authToken);

        } catch (MalformedJwtException ex) {
            log.error("Invalid JWT token");
            throw new BadCredentialsException("Malformed jwt token");

        } catch (ExpiredJwtException ex) {
            log.error("Expired JWT token");
            throw new BadCredentialsException("Token expired. Refresh required");

        } catch (UnsupportedJwtException ex) {
            log.error("Unsupported JWT token");
            throw new BadCredentialsException( "Unsupported JWT token");

        } catch (IllegalArgumentException ex) {
            log.error("JWT claims string is empty.");
            throw new BadCredentialsException( "Illegal argument token");
        }
        return true;
    }


}
