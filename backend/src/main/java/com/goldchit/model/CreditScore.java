package com.goldchit.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "credit_scores")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreditScore {

    @Id
    @Column(name = "customer_id")
    private String customerId;

    @Column(name = "customer_name")
    private String customerName;

    @Column(name = "credit_score")
    private Integer creditScore = 700;

    @Column(name = "rating")
    private String rating = "⭐⭐⭐";

    @Column(name = "total_payments")
    private Integer totalPayments = 0;

    @Column(name = "late_payments")
    private Integer latePayments = 0;

    @Column(name = "credit_points")
    private Integer creditPoints = 0;

    @Column(name = "redeemed_points")
    private Integer redeemedPoints = 0;

    @Column(name = "last_updated")
    private String lastUpdated;
}
