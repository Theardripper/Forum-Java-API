package capstone.user_api.infra.security;

import capstone.user_api.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

/**
 * Security filter responsible for JWT authentication on every incoming request.
 * <p>
 *     Extends {@link OncePerRequestFilter} to ensure execution exactly once per request.
 *     Intercepts the {@code Authorization} header, validates the JWT token, and if valid,
 *     registers the authenticated user in the {@link SecurityContextHolder}
 * </p>
 *
 * <p>Request flow:</p>
 * <pre>
 * HTTP Request
 *   --> Extract token from Authorization header
 *   --> Validate token via {@link TokenService}
 *   --> Load user from database via {@link UserRepository}
 *   --> Register authentication in SecurityContextHolder
 *   --> Continue filter chain
 * </pre>
 */
@Component
public class SecurityFilter extends OncePerRequestFilter {

    private final TokenService tokenService;
    private final UserRepository userRepository;

    /**
     * Constructs the filter with its required dependencies.
     *
     * @param tokenService  service responsible for JWT generation and validation
     * @param userRepository  repository used to load the user by login
     */
    public SecurityFilter(TokenService tokenService, UserRepository userRepository) {
        this.tokenService = tokenService;
        this.userRepository = userRepository;
    }

    /**
     * Intercepts each HTTP reques to perform JWT-based authentication.
     * <p>
     *     If a valid token is found in the {@code Authorization} header,
     *     the corresponding user is loaded from the database and registered
     *     as authenticated in the {@link SecurityContextHolder}.
     *     If no token is present or the token is invalid, the request continues unauthenticated.
     * </p>
     *
     * @param request  the incoming HTTP request
     * @param response the HTTP response
     * @param filterChain  the remaining filter chain
     * @throws ServletException  if a servlet error occurs
     * @throws IOException       if an I/O error occurs
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String token = recoverToken(request);

        if (token != null) {
            String login = tokenService.validateToken(token);

            if (login != null) {
                var userOptional = userRepository.findByLogin(login);

                if (userOptional.isPresent()) {
                    var user = userOptional.get();

                    var authorities = Collections.singletonList(
                            new SimpleGrantedAuthority("ROLE_" + user.getRole().name())
                    );

                    var authentication = new UsernamePasswordAuthenticationToken(
                            user,
                            null,
                            authorities
                    );

                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            }
        }

        filterChain.doFilter(request, response);
    }

    /**
     * Extracts the JWT token from the {@code Authorization} header.
     * <p>
     *     Expects the header to follow the format {@code Bearer <token>}.
     *     Returns {@code null} if the header is absent or does not start with {@code Bearer }.
     * </p>
     *
     * @param request the incoming HTTP request
     * @return the raw JWT token string, or {@code null} if not present
     */
    private String recoverToken(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return null;
        }
        return authHeader.replace("Bearer ", "");
    }
}