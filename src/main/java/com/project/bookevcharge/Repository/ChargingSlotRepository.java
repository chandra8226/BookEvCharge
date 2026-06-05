package com.project.bookevcharge.Repository;

import com.project.bookevcharge.Entity.ChargingSlot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChargingSlotRepository extends JpaRepository<ChargingSlot, Long> {
    
    List<ChargingSlot> findByStationId(Long stationId);
    
    List<ChargingSlot> findByStatus(ChargingSlot.SlotStatus status);
    
    List<ChargingSlot> findByConnectorId(Long connectorId);
}

