package com.project.bookevcharge.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StationDTO {
    
    private Long id;
    
    @NotBlank(message = "Station name is required")
    private String name;
    
    private String description;
    
    @NotBlank(message = "Address is required")
    private String address;
    
    private String city;
    private String state;
    private String postalCode;
    
    @NotNull(message = "Latitude is required")
    private Double latitude;
    
    @NotNull(message = "Longitude is required")
    private Double longitude;
    
    private String contactNumber;
    private String email;
    private String operatingHoursStart;
    private String operatingHoursEnd;
    private Boolean is24_7;
    private Integer totalSlots;
    private Integer availableSlots;
    private Double averageRating;
    private Integer totalReviews;
    private Double pricePerHour;
    private String imageUrl;
    private Boolean isActive;
    
    private List<ConnectorDTO> connectors;
    private List<AmenityDTO> amenities;
    private List<FacilityDTO> facilities;
    private Double distance; // Calculated distance from user's location
}


