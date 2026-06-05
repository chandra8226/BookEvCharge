package com.project.bookevcharge.Controller;

import com.project.bookevcharge.DTO.StationDTO;
import com.project.bookevcharge.Entity.Station;
import com.project.bookevcharge.Service.StationService;
import com.project.bookevcharge.Utility.LocationUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/stations")
@Slf4j
@Tag(name = "Station Management", description = "EV charging station endpoints")
public class StationController {
    
    @Autowired
    private StationService stationService;
    
    @GetMapping
    @Operation(summary = "Get all active stations")
    public ResponseEntity<List<StationDTO>> getAllStations() {
        List<Station> stations = stationService.getAllStations();
        List<StationDTO> stationDTOs = stations.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        
        log.info("Retrieved {} stations", stationDTOs.size());
        return ResponseEntity.ok(stationDTOs);
    }
    
    @GetMapping("/{stationId}")
    @Operation(summary = "Get station details by ID")
    public ResponseEntity<StationDTO> getStation(@PathVariable Long stationId) {
        Station station = stationService.getStationById(stationId);
        StationDTO stationDTO = convertToDTO(station);
        
        log.info("Retrieved station: {}", stationId);
        return ResponseEntity.ok(stationDTO);
    }
    
    @GetMapping("/nearby")
    @Operation(summary = "Get nearby stations within specified radius")
    public ResponseEntity<List<StationDTO>> getNearbyStations(
            @RequestParam Double latitude,
            @RequestParam Double longitude,
            @RequestParam(defaultValue = "10") Double radiusKm) {
        
        if (!LocationUtil.isValidCoordinate(latitude, longitude)) {
            return ResponseEntity.badRequest().build();
        }
        
        List<Station> stations = stationService.getNearbyStations(latitude, longitude, radiusKm);
        List<StationDTO> stationDTOs = stations.stream()
                .map(station -> {
                    StationDTO dto = convertToDTO(station);
                    dto.setDistance(LocationUtil.calculateDistance(latitude, longitude, station.getLatitude(), station.getLongitude()));
                    return dto;
                })
                .collect(Collectors.toList());
        
        log.info("Retrieved {} nearby stations", stationDTOs.size());
        return ResponseEntity.ok(stationDTOs);
    }
    
    @GetMapping("/nearby/paginated")
    @Operation(summary = "Get nearby stations with pagination")
    public ResponseEntity<Page<StationDTO>> getNearbyStationsPaginated(
            @RequestParam Double latitude,
            @RequestParam Double longitude,
            @RequestParam(defaultValue = "10") Double radiusKm,
            Pageable pageable) {
        
        if (!LocationUtil.isValidCoordinate(latitude, longitude)) {
            return ResponseEntity.badRequest().build();
        }
        
        Page<Station> stationsPage = stationService.getNearbyStationsPaginated(latitude, longitude, radiusKm, pageable);
        Page<StationDTO> stationDTOsPage = stationsPage.map(station -> {
            StationDTO dto = convertToDTO(station);
            dto.setDistance(LocationUtil.calculateDistance(latitude, longitude, station.getLatitude(), station.getLongitude()));
            return dto;
        });
        
        log.info("Retrieved {} nearby stations (page)", stationDTOsPage.getSize());
        return ResponseEntity.ok(stationDTOsPage);
    }
    
    @GetMapping("/city/{city}")
    @Operation(summary = "Get stations by city")
    public ResponseEntity<List<StationDTO>> getStationsByCity(@PathVariable String city) {
        List<Station> stations = stationService.getStationsByCity(city);
        List<StationDTO> stationDTOs = stations.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        
        log.info("Retrieved {} stations in city: {}", stationDTOs.size(), city);
        return ResponseEntity.ok(stationDTOs);
    }
    
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create new station (Admin only)")
    public ResponseEntity<StationDTO> createStation(@Valid @RequestBody StationDTO stationDTO) {
        Station station = stationService.createStation(stationDTO);
        StationDTO createdDTO = convertToDTO(station);
        
        log.info("Station created: {}", station.getId());
        return new ResponseEntity<>(createdDTO, HttpStatus.CREATED);
    }
    
    @PutMapping("/{stationId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update station (Admin only)")
    public ResponseEntity<StationDTO> updateStation(
            @PathVariable Long stationId,
            @Valid @RequestBody StationDTO stationDTO) {
        
        Station station = stationService.updateStation(stationId, stationDTO);
        StationDTO updatedDTO = convertToDTO(station);
        
        log.info("Station updated: {}", stationId);
        return ResponseEntity.ok(updatedDTO);
    }
    
    private StationDTO convertToDTO(Station station) {
        return StationDTO.builder()
                .id(station.getId())
                .name(station.getName())
                .description(station.getDescription())
                .address(station.getAddress())
                .city(station.getCity())
                .state(station.getState())
                .postalCode(station.getPostalCode())
                .latitude(station.getLatitude())
                .longitude(station.getLongitude())
                .contactNumber(station.getContactNumber())
                .email(station.getEmail())
                .operatingHoursStart(station.getOperatingHoursStart())
                .operatingHoursEnd(station.getOperatingHoursEnd())
                .is24_7(station.getIs24_7())
                .totalSlots(station.getTotalSlots())
                .availableSlots(station.getAvailableSlots())
                .averageRating(station.getAverageRating())
                .totalReviews(station.getTotalReviews())
                .pricePerHour(station.getPricePerHour())
                .imageUrl(station.getImageUrl())
                .isActive(station.getIsActive())
                .build();
    }
}

