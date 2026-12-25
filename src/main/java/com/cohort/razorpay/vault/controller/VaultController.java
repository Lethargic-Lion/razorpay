package com.cohort.razorpay.vault.controller;

import com.cohort.razorpay.common.enums.CardBrand;
import com.cohort.razorpay.vault.dto.request.TokenizeRequest;
import com.cohort.razorpay.vault.dto.response.TokenizeResponse;
import com.cohort.razorpay.vault.service.VaultService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/vault")
public class VaultController {

    private final VaultService vaultService;

    UUID merchantId = UUID.fromString("f47ac10b-58cc-4372-a567-0e02b2c3d479"); // TODO: Replace with actual merchant ID

    @PostMapping("/tokenize")
    public ResponseEntity<TokenizeResponse> tokenize(@Valid @RequestBody TokenizeRequest request) {
        // Implementation for tokenizing payment details
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(vaultService.tokenize(request, merchantId));
    }
}
