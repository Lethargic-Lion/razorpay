package com.cohort.razorpay.merchant.mapper;

import com.cohort.razorpay.merchant.dto.response.ApiKeyCreateResponse;
import com.cohort.razorpay.merchant.dto.response.ApiKeyResponse;
import com.cohort.razorpay.merchant.entity.ApiKey;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;


@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ApiKeyMapper {

    ApiKeyCreateResponse toCreateResponse(ApiKey apiKey);

    List<ApiKeyResponse> toResponseList(List<ApiKey> apiKeyList);
}
