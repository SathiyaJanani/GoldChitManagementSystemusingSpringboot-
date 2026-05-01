package com.goldchit.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "payments")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Payment {

    @Id
    private Long id = System.currentTimeMillis();

    @Column(name = "payment_id")
    private Long paymentId;

    @Column(name = "customer_id")
    private String customerId;

    @Column(name = "customer_name")
    private String customerName;

    @Column(name = "scheme_id")
    private String schemeId;

    @Column(name = "original_amount")
    private Double originalAmount;

    @Column(name = "payment_amount")
    private Double paymentAmount;

    @Column(name = "payment_method")
    private String paymentMethod;

    @Column(name = "payment_date")
    private String paymentDate;

    @Column(name = "join_date")
    private String joinDate;

    @Column(name = "payment_status")
    private String paymentStatus = "SUCCESSFUL";

    @Column(name = "penalty_amount")
    private Double penaltyAmount = 0.0;

    @Column(name = "late_days")
    private Integer lateDays = 0;

    @Column(name = "credit_points_earned")
    private Integer creditPointsEarned = 0;
}