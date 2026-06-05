package com.project.bookevcharge.Service;

import com.project.bookevcharge.DTO.UserLoginDTO;
import com.project.bookevcharge.DTO.UserProfileDTO;
import com.project.bookevcharge.DTO.UserRegistrationDTO;
import com.project.bookevcharge.Entity.User;
import com.project.bookevcharge.Exception.ResourceNotFoundException;
import com.project.bookevcharge.Exception.ValidationException;
import com.project.bookevcharge.Repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
public class UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    /**
     * Register a new user
     */
    @Transactional
    public User registerUser(UserRegistrationDTO registrationDTO) {
        // Validate email uniqueness
        if (userRepository.existsByEmail(registrationDTO.getEmail())) {
            throw new ValidationException("Email already registered");
        }
        
        // Validate username uniqueness
        if (userRepository.existsByUsername(registrationDTO.getUsername())) {
            throw new ValidationException("Username already taken");
        }
        
        // Create new user
        User user = User.builder()
                .username(registrationDTO.getUsername())
                .email(registrationDTO.getEmail())
                .password(passwordEncoder.encode(registrationDTO.getPassword()))
                .firstName(registrationDTO.getFirstName())
                .lastName(registrationDTO.getLastName())
                .phoneNumber(registrationDTO.getPhoneNumber())
                .vehicleType(registrationDTO.getVehicleType())
                .vehicleModel(registrationDTO.getVehicleModel())
                .vehicleLicensePlate(registrationDTO.getVehicleLicensePlate())
                .role(User.UserRole.CUSTOMER)
                .isEnabled(true)
                .isAccountNonLocked(true)
                .isAccountNonExpired(true)
                .isCredentialsNonExpired(true)
                .build();
        
        User savedUser = userRepository.save(user);
        log.info("New user registered: {}", savedUser.getUsername());
        return savedUser;
    }
    
    /**
     * Get user by ID
     */
    public User getUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));
    }
    
    /**
     * Get user by email
     */
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
    }
    
    /**
     * Get user by username
     */
    public User getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with username: " + username));
    }
    
    /**
     * Update user profile
     */
    @Transactional
    public User updateUserProfile(Long userId, UserProfileDTO profileDTO) {
        User user = getUserById(userId);
        
        if (profileDTO.getFirstName() != null) {
            user.setFirstName(profileDTO.getFirstName());
        }
        if (profileDTO.getLastName() != null) {
            user.setLastName(profileDTO.getLastName());
        }
        if (profileDTO.getPhoneNumber() != null) {
            user.setPhoneNumber(profileDTO.getPhoneNumber());
        }
        if (profileDTO.getVehicleType() != null) {
            user.setVehicleType(profileDTO.getVehicleType());
        }
        if (profileDTO.getVehicleModel() != null) {
            user.setVehicleModel(profileDTO.getVehicleModel());
        }
        if (profileDTO.getVehicleLicensePlate() != null) {
            user.setVehicleLicensePlate(profileDTO.getVehicleLicensePlate());
        }
        
        User updatedUser = userRepository.save(user);
        log.info("User profile updated: {}", userId);
        return updatedUser;
    }
    
    /**
     * Update user location
     */
    @Transactional
    public User updateUserLocation(Long userId, Double latitude, Double longitude, Boolean enableLocation) {
        User user = getUserById(userId);
        
        user.setLatitude(latitude);
        user.setLongitude(longitude);
        user.setLocationEnabled(enableLocation);
        
        User updatedUser = userRepository.save(user);
        log.info("User location updated: {}", userId);
        return updatedUser;
    }
    
    /**
     * Convert User to UserProfileDTO
     */
    public UserProfileDTO convertToProfileDTO(User user) {
        return UserProfileDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .phoneNumber(user.getPhoneNumber())
                .vehicleType(user.getVehicleType())
                .vehicleModel(user.getVehicleModel())
                .vehicleLicensePlate(user.getVehicleLicensePlate())
                .latitude(user.getLatitude())
                .longitude(user.getLongitude())
                .locationEnabled(user.getLocationEnabled())
                .role(user.getRole().name())
                .build();
    }
}

