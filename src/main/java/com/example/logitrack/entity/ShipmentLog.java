package com.example.logitrack.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "shipment_logs")
@Data
public class ShipmentLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "shipment_id")
    private Shipment shipment;

    private String status; // The status at that time
    private LocalDateTime timestamp;

    public ShipmentLog() {}

    public ShipmentLog(Shipment shipment, String status) {
        this.shipment = shipment;
        this.status = status;
        this.timestamp = LocalDateTime.now();
    }
}