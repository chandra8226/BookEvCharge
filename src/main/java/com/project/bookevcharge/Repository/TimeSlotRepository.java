package com.project.bookevcharge.Repository;

import com.project.bookevcharge.Entity.TimeSlot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TimeSlotRepository extends JpaRepository<TimeSlot, Long> {
    
    List<TimeSlot> findByChargingSlotId(Long chargingSlotId);
    
    List<TimeSlot> findByStatus(TimeSlot.TimeSlotStatus status);
}

