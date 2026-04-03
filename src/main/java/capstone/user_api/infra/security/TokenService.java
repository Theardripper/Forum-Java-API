package capstone.user_api.infra.security;

import capstone.user_api.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;

/**
 * Service responsible for generating and validating JWT tokens.
 * <p>
 *     Users the JJWT library with HMAC-SHA256 signing.
 *     The secrete key is loaded from {@code api.security.token.secret}
 *     in {@code application.properties}.
 * </p>
 */
@Service
public class TokenService {

    /**
     * Secret Key used to sign and verify JWT tokens.
     * Injected from {@code api.security.token.secret} in application properties.
     * Must be at least 32 characters for HMAC-SHA256
     */
    @Value("${api.security.token.secret}")
    private String secret;

    /**
     * Builds the {@link SecretKey} from the configured secret string.
     *
     * @return the HMAC secret key used for signing and verification
     */
    private SecretKey getKey() {
        return Keys.hmacShaKeyFor(secret.getBytes());
    }

    /**
     * Generates a signed JWT token for the given user.
     * <p>
     * The token contains the following claims:
     * <ul>
     *   <li>{@code iss} - issuer: {@code "user-api"}</li>
     *   <li>{@code sub} - subject: the user's login</li>
     *   <li>{@code id} - the user's UUID</li>
     *   <li>{@code name} - the user's full name</li>
     *   <li>{@code role} - the user's role</li>
     * </ul>
     * The token expires in 1 hour (3600 seconds) from the time of generation.
     * </p>
     *
     * @param user the authenticated user for whom the token is generated
     * @return a signed JWT token string
     */
    public String generateToken(User user) {
        return Jwts.builder()
                .issuer("user-api")
                .subject(user.getLogin())
                .claim("id", user.getId())
                .claim("name", user.getName())
                .claim("role", user.getRole().name())
                .expiration(Date.from(Instant.now().plusSeconds(3600)))
                .signWith(getKey())
                .compact();
    }

    /**
     * Validates a JWT token and returns the subject (login) if valid.
     * <p>
     * Verifies both the signature and the expiration of the token.
     * Returns {@code null} if the token is invalid, expired, or malformed.
     * </p>
     *
     * @param token the JWT token string to validate
     * @return the login (subject) extracted from the token,
     *         or {@code null} if the token is invalid
     */
    public String validateToken(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(getKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            return claims.getSubject();

        } catch (JwtException | IllegalArgumentException e) {
            return null;
        }
    }
}