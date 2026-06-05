package com.project.bookevcharge.Repository;

import com.project.bookevcharge.Entity.Booking;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    
    Optional<Booking> findByReferenceNumber(String referenceNumber);
    
    Page<Booking> findByUserId(Long userId, Pageable pageable);
    
    List<Booking> findByChargingSlotId(Long chargingSlotId);
    
    List<Booking> findByStatus(Booking.BookingStatus status);
    
    List<Booking> findByStartTimeGreaterThanEqualAndEndTimeLessThanEqual(LocalDateTime startTime, LocalDateTime endTime);
    
    Page<Booking> findByStatusAndUserId(Booking.BookingStatus status, Long userId, Pageable pageable);
    
    boolean existsByChargingSlotIdAndStartTimeAndEndTime(Long chargingSlotId, LocalDateTime startTime, LocalDateTime endTime);
}

