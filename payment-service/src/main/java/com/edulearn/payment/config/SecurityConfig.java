package com.edulearn.payment.config;

import com.edulearn.payment.security.JwtAuthFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private JwtAuthFilter jwtAuthFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth

                        // Swagger
                        .requestMatchers(
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html"
                        ).permitAll()

                        // Admin-only financial overview endpoints
                        .requestMatchers(HttpMethod.GET, "/api/payments/revenue").hasRole("Admin")
                        .requestMatchers(HttpMethod.GET, "/api/payments/subscriptions/all").hasRole("Admin")

                        // Instructor/Admin can see payments for a course they own
                        .requestMatchers(HttpMethod.GET, "/api/payments/course/**").hasAnyRole("Instructor", "Admin")

                        // Students process payments and subscribe
                        .requestMatchers(HttpMethod.POST, "/api/payments/process").hasRole("Student")
                        .requestMatchers(HttpMethod.POST, "/api/payments/subscribe").hasRole("Student")

                        // Everything else requires authentication
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}