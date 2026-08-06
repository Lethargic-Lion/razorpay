package com.cohort.razorpay.operations.entity;

import com.cohort.razorpay.common.entity.BaseEntity;
import jakarta.persistence.*;

@Entity
public class SettlementPayment extends BaseEntity {

    @EmbeddedId
    private SettlementPaymentId settlementPaymentId;

    @MapsId("settlementId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "settlement_id", nullable = false)
    private Settlement settlement;
}
