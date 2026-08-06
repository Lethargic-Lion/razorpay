package com.cohort.razorpay.merchant.service.impl;

import com.cohort.razorpay.common.enums.MerchantStatus;
import com.cohort.razorpay.common.enums.UserRole;
import com.cohort.razorpay.common.exception.DuplicateResourceException;
import com.cohort.razorpay.merchant.dto.request.MerchantSignUpRequest;
import com.cohort.razorpay.merchant.dto.response.MerchantResponse;
import com.cohort.razorpay.merchant.entity.AppUser;
import com.cohort.razorpay.merchant.entity.Merchant;
import com.cohort.razorpay.merchant.mapper.MerchantMapper;
import com.cohort.razorpay.merchant.repository.AppUserRepository;
import com.cohort.razorpay.merchant.repository.MerchantRepository;
import com.cohort.razorpay.merchant.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final AppUserRepository appUserRepository;
    private final MerchantRepository merchantRepository;
    private final MerchantMapper merchantMapper;

    @Override
    @Transactional
    public MerchantResponse signUp (MerchantSignUpRequest merchantRequest) {
        if(merchantRepository.existsByEmail(merchantRequest.email())) {
            log.warn("Merchant with email {} already exists", merchantRequest.email());
            throw new DuplicateResourceException("DUPLICATE_MERCHANT", "Merchant with email " + merchantRequest.email() + " already exists");
        }
//        Merchant merchant = Merchant.builder()
//                .email(merchantRequest.email())
//                .name(merchantRequest.name())
//                .businessType(merchantRequest.businessType())
//                .businessName(merchantRequest.businessName())
//                .status(MerchantStatus.PENDING_KYC)
//                .build();

        Merchant merchant = merchantMapper.toEntityFromSignUpRequest(merchantRequest);
        merchant.setStatus(MerchantStatus.PENDING_KYC);

        merchant = merchantRepository.save(merchant);

        AppUser appUser = AppUser.builder()
                .email(merchantRequest.email())
                .passwordHash(merchantRequest.password()) // TODO: encrypt the password before saving
                .userRole(UserRole.OWNER)
                .merchant(merchant)
                .build();

        appUserRepository.save(appUser);

//        return MerchantResponse.builder()
//                .id(merchant.getId())
//                .name(merchant.getName())
//                .email(merchant.getEmail())
//                .businessType(merchant.getBusinessName())
//                .businessTypeEnum(merchant.getBusinessType())
//                .status(merchant.getStatus())
//                .build();
        return merchantMapper.toResponse(merchant);
    }
}
