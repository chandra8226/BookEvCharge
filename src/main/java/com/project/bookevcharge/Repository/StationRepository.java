package com.project.bookevcharge.Repository;

import com.project.bookevcharge.Entity.Station;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StationRepository extends JpaRepository<Station, Long> {
    
    Optional<Station> findByName(String name);
    
    List<Station> findByCity(String city);
    
    List<Station> findByState(String state);
    
    List<Station> findByIsActiveTrue();
    
    Page<Station> findByIsActiveTrue(Pageable pageable);
    
    @Query(value = "SELECT * FROM stations WHERE is_active = true " +
            "AND (6371 * acos(cos(radians(:latitude)) * cos(radians(latitude)) * " +
            "cos(radians(longitude) - radians(:longitude)) + sin(radians(:latitude)) * " +
            "sin(radians(latitude)))) <= :radiusKm " +
            "ORDER BY (6371 * acos(cos(radians(:latitude)) * cos(radians(latitude)) * " +
            "cos(radians(longitude) - radians(:longitude)) + sin(radians(:latitude)) * " +
            "sin(radians(latitude))))", nativeQuery = true)
    List<Station> findNearbyStations(@Param("latitude") Double latitude, 
                                      @Param("longitude") Double longitude, 
                                      @Param("radiusKm") Double radiusKm);
    
    @Query(value = "SELECT * FROM stations WHERE is_active = true " +
            "AND (6371 * acos(cos(radians(:latitude)) * cos(radians(latitude)) * " +
            "cos(radians(longitude) - radians(:longitude)) + sin(radians(:latitude)) * " +
            "sin(radians(latitude)))) <= :radiusKm " +
            "ORDER BY (6371 * acos(cos(radians(:latitude)) * cos(radians(latitude)) * " +
            "cos(radians(longitude) - radians(:longitude)) + sin(radians(:latitude)) * " +
            "sin(radians(latitude))))", countQuery = "SELECT COUNT(*) FROM stations WHERE is_active = true " +
            "AND (6371 * acos(cos(radians(:latitude)) * cos(radians(latitude)) * " +
            "cos(radians(longitude) - radians(:longitude)) + sin(radians(:latitude)) * " +
            "sin(radians(latitude)))) <= :radiusKm", nativeQuery = true)
    Page<Station> findNearbyStationsPaginated(@Param("latitude") Double latitude, 
                                               @Param("longitude") Double longitude, 
                                               @Param("radiusKm") Double radiusKm, 
                                               Pageable pageable);
}

