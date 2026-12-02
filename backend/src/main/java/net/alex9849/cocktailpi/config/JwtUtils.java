package net.alex9849.cocktailpi.config;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import net.alex9849.cocktailpi.model.user.User;
import net.alex9849.cocktailpi.repository.OptionsRepository;
import net.alex9849.cocktailpi.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.lang.Nullable;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;

@Component
public class JwtUtils {
    private static final Logger logger = LoggerFactory.getLogger(JwtUtils.class);

    private final String secretKeyOptionsKey = "secretKey";
    private String secretKey;

    @Autowired
    private OptionsRepository optionsRepository;

    @Autowired
    private UserRepository userRepository;

    @Value("${alex9849.app.jwtExpirationMs}")
    private int jwtExpirationMs;

    private String getSecretKey() {
        if(secretKey == null) {
            secretKey = optionsRepository.getOption(secretKeyOptionsKey).orElse(null);
            if(secretKey == null) {
                secretKey = UUID.randomUUID().toString();
                secretKey += "-" + UUID.randomUUID().toString();
                optionsRepository.setOption(secretKeyOptionsKey, secretKey);
            }
        }
        return secretKey;
    }

    public String generateJwtToken(Authentication authentication, boolean remember) {
        User principal = (User) authentication.getPrincipal();
        Date expirationDate;
        if(remember) {
            long tenYears = 10L * 365 * 24 * 60 * 60 * 1000;
            expirationDate = new Date(new Date().getTime() + tenYears);
        } else {
            expirationDate = new Date((new Date()).getTime() + jwtExpirationMs);
        }

        return Jwts.builder()
                .subject(String.valueOf(principal.getId()))
                .issuedAt(new Date())
                .expiration(expirationDate)
                .claim("remember", remember)
                .claim("sessionKey", principal.getSessionKey())
                .signWith(getSigningKey(), Jwts.SIG.HS512)
                .compact();
    }

    private SecretKey getSigningKey() {
        // The key is stored as UUID string; its raw bytes are used as HMAC key (unchanged since jjwt 0.11,
        // so tokens issued by older versions stay valid).
        return Keys.hmacShaKeyFor(getSecretKey().getBytes(StandardCharsets.UTF_8));
    }

    private Claims parseClaims(String token) {
        return Jwts.parser().verifyWith(getSigningKey()).build().parseSignedClaims(token).getPayload();
    }

    /** @return the token's user, or null if the token is invalid, the user is locked or not the one it was issued for */
    public User getUserFromJwtToken(String token) {
        if (!validateJwtToken(token)) {
            return null;
        }
        Claims claims = parseClaims(token);
        return userRepository.findById(Long.parseLong(claims.getSubject()))
                .filter(User::isAccountNonLocked)
                .filter(user -> user.getSessionKey().equals(claims.get("sessionKey", String.class)))
                .orElse(null);
    }

    public Date getExpirationDateFromJwtToken(String token) {
        return parseClaims(token).getExpiration();
    }

    public boolean isRemember(String token) {
        return parseClaims(token).get("remember", Boolean.class);
    }

    public boolean validateJwtToken(String authToken) {
        try {
            parseClaims(authToken);
            return true;
        } catch (MalformedJwtException e) {
            logger.error("Invalid JWT token: {}", e.getMessage());
        } catch (ExpiredJwtException e) {
            logger.error("JWT token is expired: {}", e.getMessage());
        } catch (UnsupportedJwtException e) {
            logger.error("JWT token is unsupported: {}", e.getMessage());
        } catch (IllegalArgumentException e) {
            logger.error("JWT claims string is empty: {}", e.getMessage());
        } catch (JwtException e) {
            logger.error("Untrusted JWT token: {}", e.getMessage());
        }

        return false;
    }

    public String parseJwt(@Nullable String authHeaderContent) {
        if (StringUtils.hasText(authHeaderContent) && authHeaderContent.startsWith("Bearer ")) {
            return authHeaderContent.substring(7);
        }
        return null;
    }
}
