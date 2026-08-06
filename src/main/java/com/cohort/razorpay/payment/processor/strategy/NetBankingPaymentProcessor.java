package com.cohort.razorpay.payment.processor.strategy;

import com.cohort.razorpay.payment.processor.PaymentProcessor;
import com.cohort.razorpay.payment.processor.dto.PaymentProcessorRequest;
import com.cohort.razorpay.payment.processor.dto.PaymentProcessorResponse;

public class NetBankingPaymentProcessor implements PaymentProcessor {

    @Override
    public PaymentProcessorResponse charge(PaymentProcessorRequest request) {

        // Call the third party
        return null;
    }
}
