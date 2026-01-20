package com.digital_lending.loan_kyc_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import lombok.RequiredArgsConstructor;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class Securityconfig {
    private final JwtFilter jwtAuthFilter; // JwtFilter must extend OncePerRequestFilter or implement javax.servlet.Filter

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http)throws Exception{
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
        )
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/users/**").hasAnyRole("USER","KYC_AGENT")
                .requestMatchers("/kyc/**").hasRole("KYC_AGENT")
                .anyRequest().authenticated()
            )
           .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
