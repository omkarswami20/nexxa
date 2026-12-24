package com.nexashop.backend.config;

import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import com.nexashop.backend.security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    /** Every controller is served under both /api/v1 and the older /api prefix. */
    private static String[] api(String... paths) {
        return java.util.Arrays.stream(paths)
                .flatMap(path -> java.util.stream.Stream.of("/api/v1" + path, "/api" + path))
                .toArray(String[]::new);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(csrf -> csrf.disable()) // Disable CSRF for stateless APIs
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(org.springframework.http.HttpMethod.OPTIONS, "/**").permitAll() // Explicitly
                                                                                                         // allow
                                                                                                         // OPTIONS
                        // Public endpoints
                        .requestMatchers(api("/auth/login/**", "/auth/register/**", "/auth/refresh-token",
                                "/customers/otp/**", "/customers/resend-otp", "/customers/forgot-password/**",
                                "/sellers/verify", "/sellers/mobile/**", "/sellers/verification/resend"))
                        .permitAll()
                        // Seller-only endpoints (must come before the customer order rules)
                        .requestMatchers(api("/products/seller", "/products/seller/**", "/orders/seller",
                                "/orders/seller/**", "/upload/**"))
                        .hasAuthority("ROLE_SELLER")
                        // Customer-only endpoints
                        .requestMatchers(api("/cart", "/cart/**", "/orders", "/orders/**",
                                "/customers/profile", "/customers/change-password",
                                "/customers/addresses", "/customers/addresses/**"))
                        .hasAuthority("ROLE_CUSTOMER")
                        // Public resources
                        .requestMatchers("/error").permitAll()
                        .requestMatchers(org.springframework.http.HttpMethod.GET, api("/products", "/products/**",
                                "/categories", "/categories/**", "/zipcode", "/zipcode/**"))
                        .permitAll()
                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/uploads/**").permitAll()
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs", "/v3/api-docs/**",
                                "/v3/api-docs.yaml")
                        .permitAll()
                        .anyRequest().authenticated())
                // 401 (not 403) for a missing or expired token, so clients know to refresh
                .exceptionHandling(errors -> errors.authenticationEntryPoint(
                        new org.springframework.security.web.authentication.HttpStatusEntryPoint(
                                org.springframework.http.HttpStatus.UNAUTHORIZED)))
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration
                .setAllowedOrigins(List.of("http://localhost:5173", "http://localhost:3000", "http://127.0.0.1:5173"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS", "HEAD", "PATCH"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);
        configuration.setExposedHeaders(List.of("Authorization"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
