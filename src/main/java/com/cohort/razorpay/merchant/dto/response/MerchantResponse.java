package com.cohort.razorpay.merchant.dto.response;

import com.cohort.razorpay.common.enums.BusinessType;
import com.cohort.razorpay.common.enums.MerchantStatus;
import lombok.Builder;

import java.util.UUID;

@Builder
public record MerchantResponse(
        UUID id,
        String name,
        String email,
        String businessType,
        BusinessType businessTypeEnum,
        MerchantStatus status) {
}
