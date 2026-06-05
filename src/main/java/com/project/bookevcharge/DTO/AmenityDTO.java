package com.project.bookevcharge.DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AmenityDTO {
    
    private Long id;
    private String amenityType;
    private String description;
    private Boolean isAvailable;
}

