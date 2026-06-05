package com.project.bookevcharge.Repository;

import com.project.bookevcharge.Entity.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    
    List<Review> findByStationId(Long stationId);
    
    Page<Review> findByStationId(Long stationId, Pageable pageable);
    
    List<Review> findByUserId(Long userId);
    
    Page<Review> findByUserId(Long userId, Pageable pageable);
    
    Optional<Review> findByBookingId(Long bookingId);
}

