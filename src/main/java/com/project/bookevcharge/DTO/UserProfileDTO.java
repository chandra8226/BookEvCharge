package com.project.bookevcharge.DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserProfileDTO {
    
    private Long id;
    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private String phoneNumber;
    private String vehicleType;
    private String vehicleModel;
    private String vehicleLicensePlate;
    private Double latitude;
    private Double longitude;
    private Boolean locationEnabled;
    private String role;
}

