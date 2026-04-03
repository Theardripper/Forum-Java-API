package capstone.user_api.config;
import capstone.user_api.infra.security.SecurityFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Spring Security configuration for the User API.
 * <p>
 *     Defines the security filter chain, request authorization rules,
 *     and the password encoder bean used across the application.
 * </p>
 *
 * <p>
 *     The custom {@link SecurityFilter} is registered before
 *     {@link UsernamePasswordAuthenticationFilter} to ensure JWT-based
 *     authentication is processed on every request.
 * </p>
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final SecurityFilter securityFilter;

    /**
     * Constructs the security configuration with the JWT filter dependency.
     *
     * @param securityFilter the custom JWT authentication filter
     */
    public SecurityConfig(SecurityFilter securityFilter) {
        this.securityFilter = securityFilter;
    }

    /**
     * Configures the HTTP security filter chain.
     *
     * @param http the {@link HttpSecurity} builder
     * @return the configured {@link SecurityFilterChain}
     * @throws Exception if an error occurs during configuration
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth

                        .anyRequest().permitAll()
                )

                .addFilterBefore(securityFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    /**
     * Provides the {@link PasswordEncoder} bean used for hashing and verifying passwords.
     * <p>
     * Uses BCrypt with its default strength factor (10 rounds).
     * Applied during user registration in {@code UserService} and
     * credential validation in {@code AuthController}.
     * </p>
     *
     * @return a {@link BCryptPasswordEncoder} instance
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}