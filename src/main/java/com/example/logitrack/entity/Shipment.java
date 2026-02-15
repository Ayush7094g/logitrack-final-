package com.example.logitrack.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "shipments")
@Data
public class Shipment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String trackingNumber;
    private String senderName;
    private String receiverName;
    private String pickupAddress;
    private String deliveryAddress;

    // Status: CREATED, ASSIGNED, IN_TRANSIT, DELIVERED, FAILED
    @Column(nullable = false)
    private String status;

    // Link to the Driver (User)
    @ManyToOne
    @JoinColumn(name = "driver_id")
    private User driver;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.status = "CREATED"; // Default status
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}