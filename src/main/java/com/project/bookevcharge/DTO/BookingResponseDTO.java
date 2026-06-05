package com.project.bookevcharge.DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingResponseDTO {
    
    private Long id;
    private String referenceNumber;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String status;
    private Double totalCost;
    private String stationName;
    private String slotNumber;
    private String connectorType;
    private Boolean isNotifyEnabled;
    private LocalDateTime createdAt;
}

