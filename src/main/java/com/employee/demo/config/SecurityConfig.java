package com.employee.demo.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Security Configuration Class
 * Configures Spring Security with Basic Authentication
 * In-memory user credentials for demo purposes
 */
@Configuration
@EnableWebSecurity
@Slf4j
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        log.info("Configuring Spring Security with Basic Authentication");
        
        http
            .csrf().disable()
            .authorizeHttpRequests()
                .requestMatchers("/h2-console/**").permitAll()
                .requestMatchers("/actuator/**").permitAll()
                .anyRequest().authenticated()
            .and()
                .httpBasic()
            .and()
                .sessionManagement()
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            .and()
                .headers()
                .frameOptions()
                .disable();
        
        return http.build();
    }

    /**
     * Define in-memory users for authentication
     * Users are created with ROLE_USER and ROLE_ADMIN
     * 
     * Users:
     * - user / password (ROLE_USER)
     * - admin / admin (ROLE_ADMIN)
     * 
     * @return UserDetailsService with in-memory users
     */
    @Bean
    public UserDetailsService userDetailsService() {
        log.info("Creating in-memory user details service");
        
        UserDetails user = User.builder()
                .username("user")
                .password(passwordEncoder().encode("password"))
                .roles("USER")
                .build();

        UserDetails admin = User.builder()
                .username("admin")
                .password(passwordEncoder().encode("admin"))
                .roles("ADMIN", "USER")
                .build();

        log.info("Created users - user (ROLE_USER), admin (ROLE_ADMIN)");
        
        return new InMemoryUserDetailsManager(user, admin);
    }

    /**
     * Define password encoder
     * Uses BCrypt for password hashing
     * 
     * @return PasswordEncoder bean
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
