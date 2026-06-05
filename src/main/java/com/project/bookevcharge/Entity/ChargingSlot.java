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
@Table(name = "charging_slots", indexes = {
        @Index(name = "idx_slot_station", columnList = "station_id"),
        @Index(name = "idx_slot_status", columnList = "status")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChargingSlot {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotNull(message = "Station cannot be null")
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "station_id", nullable = false)
    private Station station;
    
    @NotBlank(message = "Slot number cannot be blank")
    @Column(nullable = false)
    private String slotNumber;
    
    @NotNull(message = "Connector type is required")
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "connector_id", nullable = false)
    private Connector connector;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private SlotStatus status = SlotStatus.AVAILABLE;
    
    @Column(name = "power_rating_kw")
    private Double powerRatingKW; // e.g., 50, 100, 150 kW
    
    @Column(name = "charging_type")
    private String chargingType; // e.g., "AC", "DC"
    
    @Column(name = "is_reserved")
    @Builder.Default
    private Boolean isReserved = false;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @OneToMany(mappedBy = "chargingSlot", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<TimeSlot> timeSlots = new ArrayList<>();
    
    @OneToMany(mappedBy = "chargingSlot", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Booking> bookings = new ArrayList<>();
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    public enum SlotStatus {
        AVAILABLE,
        BOOKED,
        MAINTENANCE,
        INACTIVE
    }
}

