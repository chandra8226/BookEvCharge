package com.project.bookevcharge.Repository;

import com.project.bookevcharge.Entity.Amenity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AmenityRepository extends JpaRepository<Amenity, Long> {
    
    List<Amenity> findByStationId(Long stationId);
    
    List<Amenity> findByAmenityType(String amenityType);
}

