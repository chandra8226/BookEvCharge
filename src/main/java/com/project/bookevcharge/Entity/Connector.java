package com.project.bookevcharge.Entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "connectors", indexes = {
        @Index(name = "idx_connector_station", columnList = "station_id"),
        @Index(name = "idx_connector_type", columnList = "connector_type")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Connector {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotNull(message = "Station cannot be null")
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "station_id", nullable = false)
    private Station station;
    
    @NotBlank(message = "Connector type cannot be blank")
    @Column(nullable = false)
    private String connectorType; // e.g., "Type2", "CCS", "CHAdeMO", "Tesla Supercharger"
    
    @Column(name = "description")
    private String description;
    
    @Column(name = "quantity")
    @Builder.Default
    private Integer quantity = 1;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @OneToMany(mappedBy = "connector", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<ChargingSlot> chargingSlots = new ArrayList<>();
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}

