package com.ws101.E_Proseso.Project.MCO.config;

import com.ws101.E_Proseso.Project.MCO.service.CustomUserDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.*;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.*;

import java.util.Arrays;
import java.util.List;

/**
 * Central Spring Security configuration for the E-Proseso API.
 * Configures stateless JWT-based authentication, CORS, CSRF, and
 * role-based endpoint authorization rules.
 */
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtTokenProvider          tokenProvider;
    private final CustomUserDetailsService  customUserDetailsService;

    @Value("${eproseso.cors.allowed-origins:http://localhost:5500,http://127.0.0.1:5500}")
    private String allowedOrigins;

    /**
     * Instantiates the JWT filter with its two required collaborators.
     *
     * @return a configured {@link JwtAuthenticationFilter} bean
     */
    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter() {
        return new JwtAuthenticationFilter(tokenProvider, customUserDetailsService);
    }

    /**
     * Provides the BCrypt password encoder used for hashing and verification.
     *
     * @return a {@link BCryptPasswordEncoder} instance
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Constructs the {@link AuthenticationManager} backed by a
     * {@link DaoAuthenticationProvider} that delegates to the custom
     * {@link CustomUserDetailsService} for credential lookup.
     *
     * @return a configured {@link AuthenticationManager} bean
     */
    @Bean
    public AuthenticationManager authenticationManager() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(customUserDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return new ProviderManager(authProvider);
    }

    /**
     * Defines the HTTP security filter chain.
     *
     * <ul>
     *   <li>CSRF disabled — stateless JWT API requires no CSRF protection.</li>
     *   <li>Sessions set to STATELESS — no server-side session is created.</li>
     *   <li>Public routes: {@code /api/auth/**}</li>
     *   <li>Admin-only routes: {@code /api/admin/users/**} requires ADMIN role.</li>
     *   <li>Admin/Staff routes: all other {@code /api/admin/**} requires ADMIN or STAFF.</li>
     * </ul>
     *
     * @param http the {@link HttpSecurity} builder
     * @return the built {@link SecurityFilterChain}
     * @throws Exception if the security configuration is invalid
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/api/requests/**").authenticated()
                        .requestMatchers(HttpMethod.GET,  "/api/users/me").authenticated()
                        .requestMatchers(HttpMethod.PUT,  "/api/users/me").authenticated()
                        .requestMatchers(HttpMethod.PUT,  "/api/users/me/password").authenticated()
                        .requestMatchers(HttpMethod.GET,  "/api/appointments/slots").authenticated()
                        .requestMatchers("/api/admin/users/**").hasRole("ADMIN")
                        .requestMatchers("/api/admin/requests/*/payment").hasAnyRole("ADMIN", "STAFF")
                        .requestMatchers("/api/admin/**").hasAnyRole("ADMIN", "STAFF")
                        .anyRequest().authenticated()
                );

        http.addFilterBefore(jwtAuthenticationFilter(),
                UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * Configures CORS to allow the frontend origins, standard HTTP methods,
     * and the {@code Authorization} header required by JWT.
     *
     * @return a {@link CorsConfigurationSource} applied to all {@code /**} paths
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of(
                "http://localhost:5500",
                "http://127.0.0.1:5500",
                "https://project-mcofrontend-production.up.railway.app"
        ));
        configuration.setAllowedMethods(
                Arrays.asList("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(
                Arrays.asList("Authorization", "Content-Type", "Cache-Control"));
        configuration.setExposedHeaders(List.of("Authorization"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
