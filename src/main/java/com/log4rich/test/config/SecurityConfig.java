package com.log4rich.test.config;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Security configuration to test Spring Security logging through log4Rich.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final Logger logger = LogManager.getLogger(SecurityConfig.class);

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        logger.info("Configuring Spring Security filter chain");

        http
            .csrf(csrf -> {
                csrf.disable();
                logger.debug("CSRF protection disabled for testing");
            })
            .authorizeHttpRequests(auth -> {
                logger.debug("Configuring authorization rules");
                auth
                    // Public endpoints
                    .requestMatchers("/api/log/**").permitAll()
                    .requestMatchers("/api/data/**").permitAll()
                    .requestMatchers("/actuator/**").permitAll()
                    .requestMatchers("/h2-console/**").permitAll()
                    // Secure endpoints
                    .requestMatchers("/api/admin/**").hasRole("ADMIN")
                    .anyRequest().authenticated();
                logger.info("Authorization rules configured");
            })
            .httpBasic(basic -> {
                logger.debug("HTTP Basic authentication enabled");
            })
            .headers(headers -> {
                headers.frameOptions(frame -> frame.disable());
                logger.debug("Frame options disabled for H2 console");
            });

        logger.info("Security filter chain configuration completed");
        return http.build();
    }

    @Bean
    public UserDetailsService userDetailsService() {
        logger.info("Creating in-memory user details service");

        UserDetails user = User.builder()
                .username("user")
                .password(passwordEncoder().encode("password"))
                .roles("USER")
                .build();

        UserDetails admin = User.builder()
                .username("admin")
                .password(passwordEncoder().encode("admin"))
                .roles("USER", "ADMIN")
                .build();

        logger.info("Created users: user (USER role), admin (USER, ADMIN roles)");
        return new InMemoryUserDetailsManager(user, admin);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        logger.debug("Creating BCrypt password encoder");
        return new BCryptPasswordEncoder();
    }
}
