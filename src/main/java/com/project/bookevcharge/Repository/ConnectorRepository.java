package com.project.bookevcharge.Repository;

import com.project.bookevcharge.Entity.Connector;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ConnectorRepository extends JpaRepository<Connector, Long> {
    
    List<Connector> findByStationId(Long stationId);
    
    List<Connector> findByConnectorType(String connectorType);
}

