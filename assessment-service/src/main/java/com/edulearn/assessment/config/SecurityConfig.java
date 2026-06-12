package com.edulearn.assessment.config;

import com.edulearn.assessment.security.JwtAuthFilter;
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

                        // Instructors/Admins manage quizzes and questions
                        .requestMatchers(HttpMethod.POST, "/api/quizzes").hasAnyRole("Instructor", "Admin")
                        .requestMatchers(HttpMethod.POST, "/api/quizzes/questions").hasAnyRole("Instructor", "Admin")
                        .requestMatchers(HttpMethod.PUT, "/api/quizzes/**").hasAnyRole("Instructor", "Admin")
                        .requestMatchers(HttpMethod.DELETE, "/api/quizzes/**").hasAnyRole("Instructor", "Admin")

                        // Instructors/Admins can see all attempts for a quiz
                        .requestMatchers(HttpMethod.GET, "/api/attempts/quiz/**").hasAnyRole("Instructor", "Admin")

                        // Students submit attempts
                        .requestMatchers(HttpMethod.POST, "/api/attempts/**").hasRole("Student")

                        // Everything else just needs authentication
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}