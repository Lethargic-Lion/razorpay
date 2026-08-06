package com.cohort.razorpay.payment.gateway.adapter;

import com.cohort.razorpay.common.enums.PaymentMethod;
import com.cohort.razorpay.payment.gateway.PaymentAdapter;
import com.cohort.razorpay.payment.gateway.dto.PaymentRequest;
import com.cohort.razorpay.payment.gateway.dto.PaymentResult;
import com.cohort.razorpay.payment.processor.PaymentProcessorRouter;
import com.cohort.razorpay.payment.processor.dto.PaymentProcessorRequest;
import com.cohort.razorpay.payment.processor.dto.PaymentProcessorResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;


@Component
@Slf4j
@RequiredArgsConstructor
public class NetBankingAdapter implements PaymentAdapter {

    private final PaymentProcessorRouter paymentProcessorRouter;

    @Override
    public PaymentResult initiate(PaymentRequest request) {
//        log.info("Initiating net banking payment for request: {}", request);
//        PaymentProcessorRequest paymentProcessorRequest = PaymentProcessorRequest.nonCard(
//                request.paymentId(),
//                PaymentMethod.NET_BANKING,
//                request.amount(),
//                request.methodDetails());
//
//        PaymentProcessorResponse paymentProcessorResponse = paymentProcessorRouter.charge(paymentProcessorRequest);
//
//
//
//        return switch (paymentProcessorResponse){
//            case PaymentProcessorResponse.Failure failure->
//                    new PaymentResult.Failure(failure.errorCode(), failure.errorDescription());
//
//            case PaymentProcessorResponse.Pending pending ->
//                    new PaymentResult.Pending()
//
//            case PaymentProcessorResponse.Success success -> new PaymentResult.Success(success.transactionId(), success.amount(), success.currency());
//        };
        return new PaymentResult.Failure("NET_BANKING_NOT_SUPPORTED", "Net banking payments are not supported yet.");
    }
}
