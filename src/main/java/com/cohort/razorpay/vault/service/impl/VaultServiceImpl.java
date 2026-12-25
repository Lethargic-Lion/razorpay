package com.cohort.razorpay.vault.service.impl;

import com.cohort.razorpay.common.entity.Money;
import com.cohort.razorpay.common.enums.CardBrand;
import com.cohort.razorpay.common.exception.ResourceNotFoundException;
import com.cohort.razorpay.common.util.RandomizerUtil;
import com.cohort.razorpay.payment.processor.PaymentProcessorRouter;
import com.cohort.razorpay.payment.processor.dto.PaymentProcessorRequest;
import com.cohort.razorpay.payment.processor.dto.PaymentProcessorResponse;
import com.cohort.razorpay.vault.config.VaultEncryptionConfig;
import com.cohort.razorpay.vault.dto.request.TokenizeRequest;
import com.cohort.razorpay.vault.dto.response.TokenizeResponse;
import com.cohort.razorpay.vault.entity.CardToken;
import com.cohort.razorpay.vault.entity.VaultCard;
import com.cohort.razorpay.vault.repository.CardTokenRepository;
import com.cohort.razorpay.vault.repository.VaultCardRepository;
import com.cohort.razorpay.vault.service.VaultService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.encrypt.BytesEncryptor;
import org.springframework.security.crypto.keygen.KeyGenerators;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class VaultServiceImpl implements VaultService {

    private final CardTokenRepository cardTokenRepository;
    private final VaultCardRepository vaultCardRepository;
    private final BytesEncryptor dekEncryptor;
    private final PaymentProcessorRouter paymentProcessorRouter;

    @Override
    @Transactional
    public TokenizeResponse tokenize(TokenizeRequest request, UUID merchantId) {
        // Implementation for tokenizing payment details
        String lastFour = request.pan().substring(request.pan().length() - 4);
        String bin = request.pan().substring(0, 6);
        CardBrand cardBrand = detectBrand(request.pan());

        byte[] dek = KeyGenerators.secureRandom(32).generateKey();
        byte[] encryptedPan = VaultEncryptionConfig.panEncryptor(dek).encrypt(request.pan().getBytes(StandardCharsets.UTF_8));
        byte[] encryptedDek = dekEncryptor.encrypt(dek);

        VaultCard vaultCard = vaultCardRepository.save(VaultCard.builder()
                .brand(cardBrand)
                .lastFour(lastFour)
                .bin(bin)
                .encryptedPan(encryptedPan)
                .encryptedDek(encryptedDek)
                .expiryMonth(String.valueOf(request.expiryMonth()))
                .expiryYear(String.valueOf(request.expiryYear()))
                .cardHolderName(request.cardHolderName())
                .build());

        String token = "tok_"+ RandomizerUtil.randomBase64(32);
        cardTokenRepository.save(CardToken.builder()
                        .vaultCard(vaultCard)
                        .token(token)
                        .customerId(request.customerId())
                        .merchantId(merchantId)
                .build());
        return new TokenizeResponse(token, lastFour, cardBrand, request.expiryMonth(), request.expiryYear());
    }

    @Override
    public PaymentProcessorResponse charge(UUID paymentId, String token, Money amount, Map<String, Object> methodDetails) {
        // Implementation for charging using tokenized payment details
        CardToken cardToken = cardTokenRepository.findByTokenAndRevokedAtIsNull(token)
                .orElseThrow(() -> new ResourceNotFoundException("CardToken", token));

        VaultCard vaultCard = cardToken.getVaultCard();
        byte[] decryptedPanBytes = null;
        try {
            byte[] decryptedDek = dekEncryptor.decrypt(vaultCard.getEncryptedDek());
            decryptedPanBytes = VaultEncryptionConfig.panEncryptor(decryptedDek).decrypt(vaultCard.getEncryptedPan());
            String pan = new String(decryptedPanBytes, StandardCharsets.UTF_8);
            String expiry = vaultCard.getExpiryMonth() + "/" + vaultCard.getExpiryYear();

            PaymentProcessorRequest paymentProcessorRequest = PaymentProcessorRequest.card(paymentId, pan, expiry, amount, methodDetails);
            PaymentProcessorResponse response = paymentProcessorRouter.charge(paymentProcessorRequest);
            log.info("Vault charge registered, token = {}****", token.substring(0, 4));

            return response;
        } catch (Exception e) {
            log.warn("Vault charge failed for token = {}****", token.substring(0, 4));
            return new PaymentProcessorResponse.Failure("VAULT_CHARGE_FAILED", e.getMessage());
        } finally {
            if (decryptedPanBytes != null) Arrays.fill(decryptedPanBytes, (byte) 0); // Clear sensitive data from memory
        }
    }

    private CardBrand detectBrand(String pan) {
        // Implementation for detecting card brand based on PAN
        if (pan.startsWith("4")) return CardBrand.VISA;
        if (pan.startsWith("5") || pan.startsWith("2")) return CardBrand.MASTERCARD;
        if (pan.startsWith("34") || pan.startsWith("37")) return CardBrand.AMEX;
        return CardBrand.RUPAY;
    }
}
