package com.project.bookevcharge.DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FacilityDTO {
    
    private Long id;
    private String facilityName;
    private String description;
    private Boolean isAvailable;
}

