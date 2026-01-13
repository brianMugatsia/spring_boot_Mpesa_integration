package com.hostel.payment_service.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long bookingId;
    private Long userId;
    private double amount;

    private String paymentMethod; // M-Pesa, CARD, CASH
    private String status;        // PENDING, PAID, FAILED
    private LocalDateTime paymentDate;
    private String transactionId; // M-Pesa transaction ID
}
