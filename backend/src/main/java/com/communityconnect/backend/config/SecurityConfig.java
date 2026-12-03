package com.communityconnect.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
    //creates a BCrypt password encoder
    //we'll inject this into our registration logic
    //it hashes passwords before they're saved to the database
    //BCrypt also automatically handles unique salts, so identical passwords won't produce identical hashes
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    //controls which requests are allowed through Spring Security
    //csrf.disable() disables CSRF protection, useful for initial stateless API development *will revisit when auth implemented*
    //anyReques().permitAll() allows all requests without requiring login
    //means Spring Security is installed but won't block existing endpoints
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
        return http.build();
    }
}