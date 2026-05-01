package com.goldchit.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "gold_settings")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GoldSettings {

    @Id
    private Long id = System.currentTimeMillis();

    @Column(name = "gold_rate_per_gram")
    private Double goldRatePerGram = 5000.0;

    @Column(name = "making_charge_percentage")
    private Double makingChargePercentage = 2.5;

    @Column(name = "melting_loss_percentage")
    private Double meltingLossPercentage = 1.0;

    // ✅ Officer sets this — penalty per late day
    @Column(name = "penalty_rate_per_day")
    private Double penaltyRatePerDay = 10.0;

    @Column(name = "last_updated")
    private String lastUpdated;

    @Column(name = "updated_by")
    private String updatedBy;
}