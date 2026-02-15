package com.example.logitrack.service;

import com.example.logitrack.entity.Shipment;
import com.example.logitrack.entity.ShipmentLog;
import com.example.logitrack.entity.User;
import com.example.logitrack.exception.ResourceNotFoundException;
import com.example.logitrack.repository.ShipmentLogRepository;
import com.example.logitrack.repository.ShipmentRepository;
import com.example.logitrack.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class ShipmentService {

    @Autowired
    private ShipmentRepository shipmentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ShipmentLogRepository shipmentLogRepository;

    // 1. Create Shipment
    public Shipment createShipment(Shipment shipment) {
        shipment.setTrackingNumber(UUID.randomUUID().toString());
        shipment.setStatus("CREATED");
        shipment.setCreatedAt(LocalDateTime.now());

        Shipment savedShipment = shipmentRepository.save(shipment);

        // Log creation
        logChange(savedShipment, "CREATED");

        return savedShipment;
    }

    // 2. Assign Driver
    public Shipment assignDriver(Long shipmentId, Long driverId) {
        Shipment shipment = getShipmentById(shipmentId);
        User driver = userRepository.findById(driverId)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found with id: " + driverId));

        if (!"DRIVER".equalsIgnoreCase(driver.getRole())) {
            throw new RuntimeException("User is not a Driver");
        }

        shipment.setDriver(driver);
        shipment.setStatus("ASSIGNED");

        Shipment updated = shipmentRepository.save(shipment);
        logChange(updated, "ASSIGNED to " + driver.getName());

        return updated;
    }

    // 3. Update Status (The State Machine)
    public Shipment updateStatus(Long shipmentId, String newStatus) {
        Shipment shipment = getShipmentById(shipmentId);
        String currentStatus = shipment.getStatus();

        // Validate Logic: Can't deliver if not in transit, etc.
        // Simple logic flow: CREATED -> ASSIGNED -> IN_TRANSIT -> DELIVERED
        if ("DELIVERED".equals(newStatus) && !"IN_TRANSIT".equals(currentStatus)) {
            throw new RuntimeException("Cannot mark DELIVERED unless shipment is IN_TRANSIT");
        }

        shipment.setStatus(newStatus);
        Shipment updated = shipmentRepository.save(shipment);

        logChange(updated, newStatus);

        return updated;
    }

    // 4. Getters
    public List<Shipment> getAllShipments() {
        return shipmentRepository.findAll();
    }

    public Shipment getShipmentById(Long id) {
        return shipmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment not found with id: " + id));
    }

    public List<Shipment> getShipmentsByDriver(Long driverId) {
        return shipmentRepository.findByDriverId(driverId);
    }

    // Helper to log changes
    private void logChange(Shipment shipment, String status) {
        ShipmentLog log = new ShipmentLog(shipment, status);
        shipmentLogRepository.save(log);
    }
}