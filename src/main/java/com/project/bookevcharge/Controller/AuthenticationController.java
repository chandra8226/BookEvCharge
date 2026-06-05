package com.project.bookevcharge.Controller;

import com.project.bookevcharge.DTO.UserLoginDTO;
import com.project.bookevcharge.DTO.UserRegistrationDTO;
import com.project.bookevcharge.DTO.AuthenticationResponse;
import com.project.bookevcharge.Entity.User;
import com.project.bookevcharge.Exception.ValidationException;
import com.project.bookevcharge.Security.JwtTokenProvider;
import com.project.bookevcharge.Service.CustomUserDetailsService;
import com.project.bookevcharge.Service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@Slf4j
@Tag(name = "Authentication", description = "User authentication endpoints")
public class AuthenticationController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private JwtTokenProvider tokenProvider;
    
    @Autowired
    private AuthenticationManager authenticationManager;
    
    @Autowired
    private CustomUserDetailsService userDetailsService;
    
    @PostMapping("/register")
    @Operation(summary = "Register a new user")
    public ResponseEntity<AuthenticationResponse> register(@Valid @RequestBody UserRegistrationDTO registrationDTO) {
        try {
            User user = userService.registerUser(registrationDTO);
            
            String token = tokenProvider.generateTokenFromUsername(user.getUsername());
            
            AuthenticationResponse response = AuthenticationResponse.builder()
                    .accessToken(token)
                    .tokenType("Bearer")
                    .expiresIn(86400000L)
                    .user(userService.convertToProfileDTO(user))
                    .build();
            
            log.info("User registered successfully: {}", user.getUsername());
            return new ResponseEntity<>(response, HttpStatus.CREATED);
        } catch (ValidationException e) {
            log.error("Registration error: {}", e.getMessage());
            throw e;
        }
    }
    
    @PostMapping("/login")
    @Operation(summary = "Login user")
    public ResponseEntity<AuthenticationResponse> login(@Valid @RequestBody UserLoginDTO loginDTO) {
        try {
            // Try to authenticate with email or username
            Authentication authentication;
            try {
                authentication = authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(loginDTO.getEmailOrUsername(), loginDTO.getPassword())
                );
            } catch (BadCredentialsException e) {
                // If first attempt fails, try with email
                authentication = authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(loginDTO.getEmailOrUsername(), loginDTO.getPassword())
                );
            }
            
            SecurityContextHolder.getContext().setAuthentication(authentication);
            
            String token = tokenProvider.generateToken(authentication);
            User user = userService.getUserByUsername(authentication.getName());
            
            AuthenticationResponse response = AuthenticationResponse.builder()
                    .accessToken(token)
                    .tokenType("Bearer")
                    .expiresIn(86400000L)
                    .user(userService.convertToProfileDTO(user))
                    .build();
            
            log.info("User logged in successfully: {}", authentication.getName());
            return ResponseEntity.ok(response);
        } catch (BadCredentialsException e) {
            log.error("Login failed: Invalid credentials");
            throw new BadCredentialsException("Invalid email/username or password");
        }
    }
    
    @PostMapping("/logout")
    @Operation(summary = "Logout user")
    public ResponseEntity<String> logout() {
        SecurityContextHolder.clearContext();
        log.info("User logged out successfully");
        return ResponseEntity.ok("Logged out successfully");
    }
}

