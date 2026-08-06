package com.cohort.razorpay.merchant.controller;

import com.cohort.razorpay.merchant.dto.request.MerchantSignUpRequest;
import com.cohort.razorpay.merchant.dto.response.MerchantResponse;
import com.cohort.razorpay.merchant.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/signup")
    public ResponseEntity<MerchantResponse> signUp(@RequestBody MerchantSignUpRequest merchantRequest) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                authService.signUp(merchantRequest)
        );
    }

}
