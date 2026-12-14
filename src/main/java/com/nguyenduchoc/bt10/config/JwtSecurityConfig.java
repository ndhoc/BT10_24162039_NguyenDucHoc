package com.nguyenduchoc.bt10.config;

import com.nguyenduchoc.bt10.security.JwtAuthenticationFilter;
import com.nguyenduchoc.bt10.service.CustomUserDetailsService;
import com.nguyenduchoc.bt10.service.JwtService;
import com.nguyenduchoc.bt10.service.TokenManager;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class JwtSecurityConfig {
    @Bean
    PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    @Bean
    AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, JwtService tokens,
            CustomUserDetailsService users, TokenManager sessions) throws Exception {
        return http.csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers("/", "/home", "/catalog", "/catalog/detail", "/products", "/products/detail", "/login", "/register", "/css/**", "/js/**", "/images/**", "/templates/bootstrap/**").permitAll()
                        .requestMatchers("/auth/signup", "/auth/login", "/auth/refresh", "/auth/revoke").permitAll()
                        .requestMatchers("/users/me").authenticated()
                        .requestMatchers("/users").hasRole("ADMIN")
                        .anyRequest().denyAll())
                .exceptionHandling(errors -> errors
                        .authenticationEntryPoint((request, response, exception) -> response.sendError(401))
                        .accessDeniedHandler((request, response, exception) -> response.sendError(403)))
                .addFilterBefore(new JwtAuthenticationFilter(tokens, users, sessions), UsernamePasswordAuthenticationFilter.class)
                .build();
    }
}
