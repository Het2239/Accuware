package com.example.Accuware.config;

import com.example.Accuware.security.JwtAuthFilter;
import com.example.Accuware.security.StaffUserDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.http.HttpMethod;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

// config/SecurityConfig.java
// config/SecurityConfig.java
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;
    private final StaffUserDetailsService userDetailsService;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/api/auth/**",
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/api-docs/**",
                                "/v3/api-docs/**"
                        ).permitAll()
                        // admin only endpoints
                        .requestMatchers(HttpMethod.POST, "/api/staff").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/staff/*/deactivate").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/staff/access").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/staff/*/access/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/firms").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/firms/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/firms/**").hasRole("ADMIN")
                        // everything else requires authentication
                        .anyRequest().authenticated()
                )
                .userDetailsService(userDetailsService)
                .addFilterBefore(jwtAuthFilter,
                        UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
