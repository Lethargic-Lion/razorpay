package com.cohort.razorpay.vault.service;

import com.cohort.razorpay.common.entity.Money;
import com.cohort.razorpay.payment.processor.dto.PaymentProcessorResponse;
import com.cohort.razorpay.vault.dto.request.TokenizeRequest;
import com.cohort.razorpay.vault.dto.response.TokenizeResponse;

import java.util.Map;
import java.util.UUID;

public interface VaultService {

    TokenizeResponse tokenize(TokenizeRequest request, UUID merchantId);

    PaymentProcessorResponse charge(UUID paymentId, String token, Money amount, Map<String, Object> methodDetails);
}
