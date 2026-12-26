package com.cohort.razorpay.payment.service;

import com.cohort.razorpay.payment.dto.request.PaymentInitRequest;
import com.cohort.razorpay.payment.dto.response.PaymentResponse;

import java.util.UUID;

public interface PaymentService {

    PaymentResponse initiate(UUID merchantId, PaymentInitRequest request);

    PaymentResponse capture(UUID merchantId, UUID paymentId);

    void resolveAuthorization(UUID paymentId, boolean approved, String bankRef, String errorCode, String errorDescription);
}
