package com.communityconnect.backend.security;

//sits between an incoming HTTP request and controller
    //1. Request arrives with a JWT
    //2. Backend validates the token
    //3. Backend extracts the user ID
    //4. Backend looks up that user in the database
    //5. If the user exists and is active, authentication proceeds
    //6. If the user is inactive or doesn't exist, the request is rejected

import com.communityconnect.backend.entity.User;
import com.communityconnect.backend.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter{
    //OncePerRequestFilter ensures the filter runs once per request

    private final JwtService jwtService;

    //added so the filter can check the database on each authenticated request
    private final UserRepository userRepository;


    public JwtAuthenticationFilter(JwtService jwtService, UserRepository userRepository){
        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        //authHeader -- where the frontend sends the JWT
        String authHeader = request.getHeader("Authorization");
        //bearer -- identifies the authorization scheme
        if(authHeader == null || !authHeader.startsWith("Bearer ")){
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);
        //.isTokenValid -- checks signature and expiration
        //SecurityContextHolder -- stores the authenticated identity for the current request
        if(jwtService.isTokenValid(token) && SecurityContextHolder.getContext().getAuthentication() == null){
            Long userId = jwtService.extractUserId(token);
            User user = userRepository.findById(userId).orElse(null);
            if (user != null && user.isActive()) {
                //authenticate the request
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                userId,
                                null,
                                java.util.Collections.emptyList()
                        );

                authentication.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request)
                );

                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        }
        filterChain.doFilter(request, response);
    }

    //storing the user's database ID as the authenticated principal
    //useful later when we implement organization-specific permissions
}
