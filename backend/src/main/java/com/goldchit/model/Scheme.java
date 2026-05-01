package com.goldchit.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "schemes")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Scheme {

    @Id
    @Column(name = "scheme_id")
    private String schemeId;

    @Column(name = "scheme_name", nullable = false)
    private String schemeName;

    @Column(name = "scheme_type")
    private String schemeType; // Fixed / Flexible

    @Column(name = "duration_months")
    private Integer durationMonths;

    @Column(name = "monthly_amount")
    private Double monthlyAmount;

    @Column(name = "min_amount")
    private Double minAmount;

    @Column(name = "max_amount")
    private Double maxAmount;

    @Column(name = "start_date")
    private String startDate;

    @Column(name = "status")
    private String status = "Active";

    @Column(name = "reason")
    private String reason;

    @Column(name = "making_charge_percentage")
    private Double makingChargePercentage = 2.5;

    @Column(name = "melting_loss_percentage")
    private Double meltingLossPercentage = 1.0;
}
