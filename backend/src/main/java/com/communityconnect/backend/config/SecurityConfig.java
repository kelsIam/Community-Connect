package com.communityconnect.backend.config;

import com.communityconnect.backend.security.JwtAuthenticationFilter;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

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

    //registration and login remain public
    //other endpoints require a valid JWT
    //Spring Security uses your JwtAuthenticationFilter to authenticate requests
    //the backend operates statelessly (it doesn't maintain server-side login sessions)
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session
                        //stateless doesn't use server-side sessions to remember logins
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(exception -> exception
                        //tells Spring Security to return 401 when an unauthenticated request attempts to access protected endpoint
                        .authenticationEntryPoint((request, response,
                                                   authException) ->
                                response
                                        .sendError(HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized"))
                )
                .authorizeHttpRequests(auth -> auth
                        /// api/users allows registration without a token
                        /// api/users/login allows login wihtou a token
                        .requestMatchers(HttpMethod.POST, "/api/users").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/users/login").permitAll()
                        //makes org browsing public for guests without opening uo org creation, editing, or deletion
                        .requestMatchers(HttpMethod.GET, "/api/organizations").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/organizations/**").permitAll()
                        //authenticated() runs JWT filter before Spring's username/password authentication filter
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    //temporarily protecting every endpoint except registration and login
    //later -- refine the rules to support public browsing and organization-specific roles

    @Bean
    public FilterRegistrationBean<JwtAuthenticationFilter> jwtFilterRegistration(
            JwtAuthenticationFilter filter) {

        FilterRegistrationBean<JwtAuthenticationFilter> registration =
                new FilterRegistrationBean<>(filter);

        registration.setEnabled(false);

        return registration;
    }
}