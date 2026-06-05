package com.project.bookevcharge.Entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "time_slots", indexes = {
        @Index(name = "idx_time_slot_charging_slot", columnList = "charging_slot_id"),
        @Index(name = "idx_time_slot_status", columnList = "status")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TimeSlot {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotNull(message = "Charging slot cannot be null")
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "charging_slot_id", nullable = false)
    private ChargingSlot chargingSlot;
    
    @NotNull(message = "Start time is required")
    @Column(nullable = false)
    private LocalTime startTime;
    
    @NotNull(message = "End time is required")
    @Column(nullable = false)
    private LocalTime endTime;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private TimeSlotStatus status = TimeSlotStatus.AVAILABLE;
    
    @Column(name = "price_per_slot")
    private Double pricePerSlot;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    public enum TimeSlotStatus {
        AVAILABLE,
        BOOKED,
        BLOCKED
    }
}

