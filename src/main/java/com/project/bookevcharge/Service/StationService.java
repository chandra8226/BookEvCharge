package com.project.bookevcharge.Service;

import com.project.bookevcharge.DTO.StationDTO;
import com.project.bookevcharge.Entity.Station;
import com.project.bookevcharge.Exception.ResourceNotFoundException;
import com.project.bookevcharge.Repository.StationRepository;
import com.project.bookevcharge.Utility.LocationUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
public class StationService {
    
    @Autowired
    private StationRepository stationRepository;
    
    /**
     * Get all active stations
     */
    public List<Station> getAllStations() {
        return stationRepository.findByIsActiveTrue();
    }
    
    /**
     * Get station by ID
     */
    public Station getStationById(Long stationId) {
        return stationRepository.findById(stationId)
                .orElseThrow(() -> new ResourceNotFoundException("Station not found with ID: " + stationId));
    }
    
    /**
     * Get nearby stations within specified radius
     */
    public List<Station> getNearbyStations(Double latitude, Double longitude, Double radiusKm) {
        if (!LocationUtil.isValidCoordinate(latitude, longitude)) {
            throw new IllegalArgumentException("Invalid coordinates provided");
        }
        
        return stationRepository.findNearbyStations(latitude, longitude, radiusKm);
    }
    
    /**
     * Get nearby stations with pagination
     */
    public Page<Station> getNearbyStationsPaginated(Double latitude, Double longitude, Double radiusKm, Pageable pageable) {
        if (!LocationUtil.isValidCoordinate(latitude, longitude)) {
            throw new IllegalArgumentException("Invalid coordinates provided");
        }
        
        return stationRepository.findNearbyStationsPaginated(latitude, longitude, radiusKm, pageable);
    }
    
    /**
     * Search stations by city
     */
    public List<Station> getStationsByCity(String city) {
        return stationRepository.findByCity(city);
    }
    
    /**
     * Create new station (Admin only)
     */
    @Transactional
    public Station createStation(StationDTO stationDTO) {
        Station station = Station.builder()
                .name(stationDTO.getName())
                .description(stationDTO.getDescription())
                .address(stationDTO.getAddress())
                .city(stationDTO.getCity())
                .state(stationDTO.getState())
                .postalCode(stationDTO.getPostalCode())
                .latitude(stationDTO.getLatitude())
                .longitude(stationDTO.getLongitude())
                .contactNumber(stationDTO.getContactNumber())
                .email(stationDTO.getEmail())
                .operatingHoursStart(stationDTO.getOperatingHoursStart())
                .operatingHoursEnd(stationDTO.getOperatingHoursEnd())
                .is24_7(stationDTO.getIs24_7())
                .totalSlots(stationDTO.getTotalSlots())
                .availableSlots(stationDTO.getAvailableSlots())
                .pricePerHour(stationDTO.getPricePerHour())
                .imageUrl(stationDTO.getImageUrl())
                .isActive(true)
                .build();
        
        Station savedStation = stationRepository.save(station);
        log.info("New station created: {} at {}", savedStation.getName(), savedStation.getAddress());
        return savedStation;
    }
    
    /**
     * Update station
     */
    @Transactional
    public Station updateStation(Long stationId, StationDTO stationDTO) {
        Station station = getStationById(stationId);
        
        if (stationDTO.getName() != null) station.setName(stationDTO.getName());
        if (stationDTO.getDescription() != null) station.setDescription(stationDTO.getDescription());
        if (stationDTO.getAddress() != null) station.setAddress(stationDTO.getAddress());
        if (stationDTO.getCity() != null) station.setCity(stationDTO.getCity());
        if (stationDTO.getState() != null) station.setState(stationDTO.getState());
        if (stationDTO.getPostalCode() != null) station.setPostalCode(stationDTO.getPostalCode());
        if (stationDTO.getLatitude() != null) station.setLatitude(stationDTO.getLatitude());
        if (stationDTO.getLongitude() != null) station.setLongitude(stationDTO.getLongitude());
        if (stationDTO.getContactNumber() != null) station.setContactNumber(stationDTO.getContactNumber());
        if (stationDTO.getEmail() != null) station.setEmail(stationDTO.getEmail());
        if (stationDTO.getOperatingHoursStart() != null) station.setOperatingHoursStart(stationDTO.getOperatingHoursStart());
        if (stationDTO.getOperatingHoursEnd() != null) station.setOperatingHoursEnd(stationDTO.getOperatingHoursEnd());
        if (stationDTO.getIs24_7() != null) station.setIs24_7(stationDTO.getIs24_7());
        if (stationDTO.getPricePerHour() != null) station.setPricePerHour(stationDTO.getPricePerHour());
        if (stationDTO.getImageUrl() != null) station.setImageUrl(stationDTO.getImageUrl());
        
        Station updatedStation = stationRepository.save(station);
        log.info("Station updated: {}", stationId);
        return updatedStation;
    }
    
    /**
     * Update available slots
     */
    @Transactional
    public void updateAvailableSlots(Long stationId, Integer availableSlots) {
        Station station = getStationById(stationId);
        station.setAvailableSlots(availableSlots);
        stationRepository.save(station);
    }
    
    /**
     * Update station rating
     */
    @Transactional
    public void updateStationRating(Long stationId, Double averageRating, Integer totalReviews) {
        Station station = getStationById(stationId);
        station.setAverageRating(averageRating);
        station.setTotalReviews(totalReviews);
        stationRepository.save(station);
    }
}

