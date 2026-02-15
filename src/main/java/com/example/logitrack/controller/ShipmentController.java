package com.example.logitrack.controller;

import com.example.logitrack.entity.Shipment;
import com.example.logitrack.service.ShipmentService; // Will be created next
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/shipments")
@CrossOrigin(origins = "*")
public class ShipmentController {

    @Autowired
    private ShipmentService shipmentService;

    // 1. Create a Shipment (Manager Only)
    @PostMapping
    public ResponseEntity<Shipment> createShipment(@RequestBody Shipment shipment) {
        return ResponseEntity.ok(shipmentService.createShipment(shipment));
    }

    // 2. Get All Shipments (Admin/Manager)
    @GetMapping
    public ResponseEntity<List<Shipment>> getAllShipments() {
        return ResponseEntity.ok(shipmentService.getAllShipments());
    }

    // 3. Get Shipment by ID
    @GetMapping("/{id}")
    public ResponseEntity<Shipment> getShipmentById(@PathVariable Long id) {
        return ResponseEntity.ok(shipmentService.getShipmentById(id));
    }

    // 4. Update Shipment Status (Driver/Manager)
    @PatchMapping("/{id}/status")
    public ResponseEntity<Shipment> updateStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        return ResponseEntity.ok(shipmentService.updateStatus(id, status));
    }

    // 5. Assign Driver (Manager Only)
    @PatchMapping("/{id}/assign")
    public ResponseEntity<Shipment> assignDriver(
            @PathVariable Long id,
            @RequestParam Long driverId) {
        return ResponseEntity.ok(shipmentService.assignDriver(id, driverId));
    }

    // 6. Get Shipments for specific driver (Driver Dashboard)
    @GetMapping("/driver/{driverId}")
    public ResponseEntity<List<Shipment>> getDriverShipments(@PathVariable Long driverId) {
        return ResponseEntity.ok(shipmentService.getShipmentsByDriver(driverId));
    }
}