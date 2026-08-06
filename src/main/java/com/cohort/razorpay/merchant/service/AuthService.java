package com.cohort.razorpay.merchant.service;

import com.cohort.razorpay.merchant.dto.request.MerchantSignUpRequest;
import com.cohort.razorpay.merchant.dto.response.MerchantResponse;

public interface AuthService {
    MerchantResponse signUp (MerchantSignUpRequest merchantRequest);
}
