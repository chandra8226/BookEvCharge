package com.project.bookevcharge.Config;

import com.project.bookevcharge.Entity.*;
import com.project.bookevcharge.Repository.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Seeds the database with sample data on application startup.
 * Only runs when the "dev" profile is active (set in application.properties).
 */
@Component
@Profile("dev")
@Slf4j
public class DataInitializer implements CommandLineRunner {

    @Autowired private UserRepository userRepository;
    @Autowired private StationRepository stationRepository;
    @Autowired private ConnectorRepository connectorRepository;
    @Autowired private ChargingSlotRepository chargingSlotRepository;
    @Autowired private AmenityRepository amenityRepository;
    @Autowired private FacilityRepository facilityRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            log.info("Database already seeded — skipping DataInitializer");
            return;
        }

        log.info("=== Seeding database with sample data ===");

        // ── Users ──────────────────────────────────────────────────
        User admin = userRepository.save(User.builder()
                .username("admin")
                .email("admin@bookevcharge.com")
                .password(passwordEncoder.encode("admin123"))
                .firstName("Admin")
                .lastName("User")
                .phoneNumber("9000000001")
                .role(User.UserRole.ADMIN)
                .isEnabled(true)
                .isAccountNonLocked(true)
                .isAccountNonExpired(true)
                .isCredentialsNonExpired(true)
                .build());

        User customer = userRepository.save(User.builder()
                .username("john_doe")
                .email("john@example.com")
                .password(passwordEncoder.encode("password123"))
                .firstName("John")
                .lastName("Doe")
                .phoneNumber("9000000002")
                .vehicleType("Tesla")
                .vehicleModel("Model 3")
                .vehicleLicensePlate("MH01AB1234")
                .latitude(19.0760)
                .longitude(72.8777)
                .locationEnabled(true)
                .role(User.UserRole.CUSTOMER)
                .isEnabled(true)
                .isAccountNonLocked(true)
                .isAccountNonExpired(true)
                .isCredentialsNonExpired(true)
                .build());

        User owner = userRepository.save(User.builder()
                .username("station_owner")
                .email("owner@evstation.com")
                .password(passwordEncoder.encode("owner123"))
                .firstName("Raj")
                .lastName("Patel")
                .phoneNumber("9000000003")
                .role(User.UserRole.STATION_OWNER)
                .isEnabled(true)
                .isAccountNonLocked(true)
                .isAccountNonExpired(true)
                .isCredentialsNonExpired(true)
                .build());

        log.info("Created users: admin, john_doe, station_owner");

        // ── Station 1: Mumbai ──────────────────────────────────────
        Station station1 = stationRepository.save(Station.builder()
                .name("GreenCharge Hub — Andheri")
                .description("Fast-charging hub located near Andheri station with 24/7 access, lounge, and refreshments.")
                .address("Plot 42, MIDC Road, Andheri East")
                .city("Mumbai")
                .state("Maharashtra")
                .postalCode("400069")
                .latitude(19.1136)
                .longitude(72.8697)
                .contactNumber("022-40001111")
                .email("andheri@greencharge.in")
                .operatingHoursStart("00:00")
                .operatingHoursEnd("23:59")
                .is24_7(true)
                .totalSlots(6)
                .availableSlots(4)
                .averageRating(4.5)
                .totalReviews(28)
                .pricePerHour(12.50)
                .isActive(true)
                .build());

        // ── Station 2: Pune ────────────────────────────────────────
        Station station2 = stationRepository.save(Station.builder()
                .name("VoltUp Station — Hinjewadi")
                .description("Located in the IT hub, perfect for professionals to charge during work hours.")
                .address("Phase 2, Rajiv Gandhi Infotech Park, Hinjewadi")
                .city("Pune")
                .state("Maharashtra")
                .postalCode("411057")
                .latitude(18.5912)
                .longitude(73.7389)
                .contactNumber("020-30002222")
                .email("hinjewadi@voltup.in")
                .operatingHoursStart("06:00")
                .operatingHoursEnd("22:00")
                .is24_7(false)
                .totalSlots(4)
                .availableSlots(3)
                .averageRating(4.2)
                .totalReviews(15)
                .pricePerHour(10.00)
                .isActive(true)
                .build());

        // ── Station 3: Bangalore ───────────────────────────────────
        Station station3 = stationRepository.save(Station.builder()
                .name("ElectraDrive — Whitefield")
                .description("Premium charging station with Tesla Superchargers and café.")
                .address("ITPL Road, Whitefield")
                .city("Bangalore")
                .state("Karnataka")
                .postalCode("560066")
                .latitude(12.9698)
                .longitude(77.7500)
                .contactNumber("080-50003333")
                .email("whitefield@electradrive.in")
                .operatingHoursStart("07:00")
                .operatingHoursEnd("23:00")
                .is24_7(false)
                .totalSlots(8)
                .availableSlots(6)
                .averageRating(4.8)
                .totalReviews(42)
                .pricePerHour(15.00)
                .isActive(true)
                .build());

        log.info("Created 3 stations");

        // ── Connectors ─────────────────────────────────────────────
        Connector ccs1 = connectorRepository.save(Connector.builder()
                .station(station1).connectorType("CCS").description("Combined Charging System — 150 kW").quantity(3).build());
        Connector type2_1 = connectorRepository.save(Connector.builder()
                .station(station1).connectorType("Type2").description("AC Type 2 — 22 kW").quantity(3).build());

        Connector chademo2 = connectorRepository.save(Connector.builder()
                .station(station2).connectorType("CHAdeMO").description("CHAdeMO DC — 50 kW").quantity(2).build());
        Connector type2_2 = connectorRepository.save(Connector.builder()
                .station(station2).connectorType("Type2").description("AC Type 2 — 22 kW").quantity(2).build());

        Connector tesla3 = connectorRepository.save(Connector.builder()
                .station(station3).connectorType("Tesla Supercharger").description("Tesla V3 Supercharger — 250 kW").quantity(4).build());
        Connector ccs3 = connectorRepository.save(Connector.builder()
                .station(station3).connectorType("CCS").description("Combined Charging System — 150 kW").quantity(4).build());

        log.info("Created connectors for all stations");

        // ── Charging Slots ─────────────────────────────────────────
        createSlots(station1, ccs1, "DC", 150.0, 1, 3);
        createSlots(station1, type2_1, "AC", 22.0, 4, 6);

        createSlots(station2, chademo2, "DC", 50.0, 1, 2);
        createSlots(station2, type2_2, "AC", 22.0, 3, 4);

        createSlots(station3, tesla3, "DC", 250.0, 1, 4);
        createSlots(station3, ccs3, "DC", 150.0, 5, 8);

        log.info("Created charging slots for all stations");

        // ── Amenities ──────────────────────────────────────────────
        createAmenities(station1, List.of("WiFi", "Restroom", "Parking", "CCTV", "Lounge"));
        createAmenities(station2, List.of("WiFi", "Parking", "Restroom"));
        createAmenities(station3, List.of("WiFi", "Restroom", "Parking", "Restaurant", "Shopping", "Lounge"));

        log.info("Created amenities");

        // ── Facilities ─────────────────────────────────────────────
        createFacilities(station1, List.of("Covered Parking", "24/7 Security"));
        createFacilities(station2, List.of("Open Parking"));
        createFacilities(station3, List.of("Covered Parking", "VIP Lounge", "Café", "Kids Play Area"));

        log.info("Created facilities");

        log.info("=== Database seeding complete ===");
        log.info("Test credentials:");
        log.info("  Admin    — admin / admin123");
        log.info("  Customer — john_doe / password123");
        log.info("  Owner   — station_owner / owner123");
    }

    private void createSlots(Station station, Connector connector, String chargingType,
                             Double powerKW, int from, int to) {
        for (int i = from; i <= to; i++) {
            chargingSlotRepository.save(ChargingSlot.builder()
                    .station(station)
                    .connector(connector)
                    .slotNumber(station.getName().substring(0, 2).toUpperCase() + "-" + String.format("%02d", i))
                    .chargingType(chargingType)
                    .powerRatingKW(powerKW)
                    .status(ChargingSlot.SlotStatus.AVAILABLE)
                    .isReserved(false)
                    .build());
        }
    }

    private void createAmenities(Station station, List<String> types) {
        for (String type : types) {
            amenityRepository.save(Amenity.builder()
                    .station(station)
                    .amenityType(type)
                    .description(type + " available at " + station.getName())
                    .isAvailable(true)
                    .build());
        }
    }

    private void createFacilities(Station station, List<String> names) {
        for (String name : names) {
            facilityRepository.save(Facility.builder()
                    .station(station)
                    .facilityName(name)
                    .description(name + " at " + station.getName())
                    .isAvailable(true)
                    .build());
        }
    }
}

