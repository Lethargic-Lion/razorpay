package com.cohort.razorpay.payment.gateway;

import com.cohort.razorpay.payment.gateway.dto.PaymentRequest;
import com.cohort.razorpay.payment.gateway.dto.PaymentResult;

public interface PaymentAdapter {

    PaymentResult initiate(PaymentRequest request);
}
