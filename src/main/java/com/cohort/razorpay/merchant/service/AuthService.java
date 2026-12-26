package com.cohort.razorpay.merchant.service;

import com.cohort.razorpay.merchant.dto.request.LoginRequest;
import com.cohort.razorpay.merchant.dto.request.MerchantSignUpRequest;
import com.cohort.razorpay.merchant.dto.response.LoginResponse;
import com.cohort.razorpay.merchant.dto.response.MerchantResponse;

public interface AuthService {
    MerchantResponse signUp (MerchantSignUpRequest merchantRequest);

    LoginResponse login(LoginRequest request);
}
