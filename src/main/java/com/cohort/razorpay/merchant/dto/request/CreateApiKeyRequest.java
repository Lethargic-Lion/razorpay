package com.cohort.razorpay.merchant.dto.request;

import com.cohort.razorpay.common.enums.Environment;

public record CreateApiKeyRequest(
        Environment environment
) {
}
