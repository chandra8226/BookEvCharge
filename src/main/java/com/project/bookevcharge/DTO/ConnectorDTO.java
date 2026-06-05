package com.project.bookevcharge.DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConnectorDTO {
    
    private Long id;
    private String connectorType;
    private String description;
    private Integer quantity;
}

