package com.campusmart.campus_mart.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    "/api/auth/**",
                    "/api/categories/**",
                    "/api/listings/**",
                    "/api/sellers/**",
                    "/api/transactions/**",
                    "/api/wishlists/**",
                    "/api/messages/**",
                    "/api/notifications/**",
                    "/api/reviews/**",
                    "/api/admin/**",
                    "/api/users/*/dashboard",
                    "/api/cart/**",
                    "/api/orders/**"
                ).permitAll()
                .anyRequest().authenticated()
            );
        return http.build();
    }
}
