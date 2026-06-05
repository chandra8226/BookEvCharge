package com.project.bookevcharge.Controller;

import com.project.bookevcharge.DTO.UserProfileDTO;
import com.project.bookevcharge.Entity.User;
import com.project.bookevcharge.Service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@Slf4j
@Tag(name = "User Management", description = "User profile and management endpoints")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    @GetMapping("/profile")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get current user profile")
    public ResponseEntity<UserProfileDTO> getCurrentUserProfile() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        
        User user = userService.getUserByUsername(username);
        UserProfileDTO profileDTO = userService.convertToProfileDTO(user);
        
        log.info("User profile retrieved: {}", username);
        return ResponseEntity.ok(profileDTO);
    }
    
    @GetMapping("/{userId}")
    @Operation(summary = "Get user profile by ID")
    public ResponseEntity<UserProfileDTO> getUserProfile(@PathVariable Long userId) {
        User user = userService.getUserById(userId);
        UserProfileDTO profileDTO = userService.convertToProfileDTO(user);
        
        log.info("User profile retrieved: {}", userId);
        return ResponseEntity.ok(profileDTO);
    }
    
    @PutMapping("/profile")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Update user profile")
    public ResponseEntity<UserProfileDTO> updateUserProfile(@Valid @RequestBody UserProfileDTO profileDTO) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        
        User user = userService.getUserByUsername(username);
        User updatedUser = userService.updateUserProfile(user.getId(), profileDTO);
        UserProfileDTO updatedProfileDTO = userService.convertToProfileDTO(updatedUser);
        
        log.info("User profile updated: {}", username);
        return ResponseEntity.ok(updatedProfileDTO);
    }
    
    @PutMapping("/location")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Update user location")
    public ResponseEntity<UserProfileDTO> updateUserLocation(
            @RequestParam Double latitude,
            @RequestParam Double longitude,
            @RequestParam(defaultValue = "true") Boolean enableLocation) {
        
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        
        User user = userService.getUserByUsername(username);
        User updatedUser = userService.updateUserLocation(user.getId(), latitude, longitude, enableLocation);
        UserProfileDTO updatedProfileDTO = userService.convertToProfileDTO(updatedUser);
        
        log.info("User location updated: {}", username);
        return ResponseEntity.ok(updatedProfileDTO);
    }
}

