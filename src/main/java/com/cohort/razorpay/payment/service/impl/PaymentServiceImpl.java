package com.cohort.razorpay.payment.service.impl;

import com.cohort.razorpay.common.enums.OrderStatus;
import com.cohort.razorpay.common.enums.PaymentEvent;
import com.cohort.razorpay.common.enums.PaymentStatus;
import com.cohort.razorpay.common.exception.BusinessRuleViolationException;
import com.cohort.razorpay.common.exception.ResourceNotFoundException;
import com.cohort.razorpay.payment.dto.request.PaymentInitRequest;
import com.cohort.razorpay.payment.dto.response.PaymentResponse;
import com.cohort.razorpay.payment.entity.OrderRecord;
import com.cohort.razorpay.payment.entity.Payment;
import com.cohort.razorpay.payment.gateway.PaymentGatewayRouter;
import com.cohort.razorpay.payment.gateway.dto.PaymentRequest;
import com.cohort.razorpay.payment.gateway.dto.PaymentResult;
import com.cohort.razorpay.payment.mapper.PaymentMapper;
import com.cohort.razorpay.payment.repository.OrderRepository;
import com.cohort.razorpay.payment.repository.PaymentRepository;
import com.cohort.razorpay.payment.service.PaymentService;
import com.cohort.razorpay.payment.statemachine.PaymentTransitionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentGatewayRouter paymentGatewayRouter;
    private final PaymentMapper paymentMapper;
    private final PaymentTransitionService paymentTransitionService;

    @Override
    @Transactional()
    public PaymentResponse initiate(UUID merchantId, PaymentInitRequest request) {
        OrderRecord order = orderRepository.findByIdAndMerchantId(request.orderId(), merchantId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", request.orderId()));

        if(order.getOrderStatus() != OrderStatus.CREATED && order.getOrderStatus() != OrderStatus.ATTEMPTED) {
            throw new BusinessRuleViolationException("ORDER_NOT_PAYABLE",
                    "Order cannot accept payment in status: "+order.getOrderStatus());
        }

        order.setOrderStatus(OrderStatus.ATTEMPTED);
        order.setAttempts(order.getAttempts()+1);

        Payment payment = Payment.builder()
                .order(order)
                .merchantId(merchantId)
                .amount(order.getAmount())
                .status(PaymentStatus.CREATED)
                .method(request.method())
                .idempotencyKey(UUID.randomUUID().toString())
                .methodDetails(request.methodDetails())
                .build();
        payment = paymentRepository.save(payment);

        PaymentRequest paymentRequest = new PaymentRequest(payment.getId(),
                request.orderId(), merchantId,
                order.getAmount(), request.method(),
                request.methodDetails());

        paymentTransitionService.apply(payment, PaymentEvent.AUTHORIZE_ATTEMPT);
        PaymentResult result = paymentGatewayRouter.initiate(paymentRequest);

        switch (result) {
            case PaymentResult.Pending pending -> payment.setProcessorReference(pending.registrationRef());
            case PaymentResult.Failure failure -> {
//                payment.setStatus(PaymentStatus.FAIlED);
                paymentTransitionService.apply(payment, PaymentEvent.AUTHORIZE_FAILURE);
                payment.setErrorCode(failure.errorCode());
                payment.setErrorDescription(failure.errorDescription());
            }
            case PaymentResult.Success success -> {
                log.warn("Invalid State");
                return null;
            }
        }

        payment = paymentRepository.save(payment);
        orderRepository.save(order);

        // TODO: send an outbox (kafka event)

        return paymentMapper.toResponse(payment);
    }

    @Override
    public PaymentResponse capture(UUID merchantId, UUID paymentId) {
        Payment payment = paymentRepository.findByIdAndMerchantId(paymentId, merchantId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", paymentId));

        paymentTransitionService.apply(payment, PaymentEvent.CAPTURE_REQUEST);
        PaymentResult paymentResult = paymentGatewayRouter.capture(payment.getMethod(), paymentId);

        if(paymentResult instanceof PaymentResult.Success success) {
            paymentTransitionService.apply(payment, PaymentEvent.CAPTURE_SUCCESS);
            payment.setCapturedAt(LocalDateTime.now());
            log.info("Payment captured, paymentID: {}", paymentId);
        } else if(paymentResult instanceof PaymentResult.Failure failure) {
            paymentTransitionService.apply(payment, PaymentEvent.CAPTURE_FAILURE);
            payment.setErrorCode(failure.errorCode());
            payment.setErrorDescription(failure.errorDescription());
            log.warn("Payment capture failed, paymentID: {}, errorCode: {}, errorDescription: {}", paymentId, failure.errorCode(), failure.errorDescription());
        }
        payment = paymentRepository.save(payment);
        // TODO: send an outbox (kafka event)
        return paymentMapper.toResponse(payment);

//        if(payment.getStatus() != PaymentStatus.CREATED) {
//            throw new BusinessRuleViolationException("PAYMENT_NOT_CAPTUREABLE",
//                    "Payment cannot be captured in status: "+payment.getStatus());
//        }
//
//        PaymentResult result = paymentGatewayRouter.capture(payment);
//
//        switch (result) {
//            case PaymentResult.Pending pending -> payment.setProcessorReference(pending.registrationRef());
//            case PaymentResult.Failure failure -> {
//                payment.setStatus(PaymentStatus.FAIlED);
//                payment.setErrorCode(failure.errorCode());
//                payment.setErrorDescription(failure.errorDescription());
//            }
//            case PaymentResult.Success success -> {
//                payment.setStatus(PaymentStatus.SUCCESS);
//                payment.setProcessorReference(success.processorReference());
//                payment.setBankReference(success.bankReference());
//            }
//        }
//
//        payment = paymentRepository.save(payment);
//
//        return paymentMapper.toResponse(payment);
    }

    @Override
    @Transactional
    public void resolveAuthorization(UUID paymentId, boolean approved, String bankRef, String errorCode, String errorDescription) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", paymentId));

        if(payment.getStatus() != PaymentStatus.AUTHORIZING) {
            log.warn("Payment is not in Authorizing state, paymentId: {}, status: {}", paymentId, payment.getStatus());
            return;
        }

        OrderRecord orderRecord = payment.getOrder();

        if(approved) {
            paymentTransitionService.apply(payment, PaymentEvent.AUTHORIZE_SUCCESS);
            payment.setBankReference(bankRef);
            payment.setAuthorizedAt(LocalDateTime.now());

            // Auto-capture
            paymentTransitionService.apply(payment, PaymentEvent.CAPTURE_REQUEST);
            PaymentResult captureResult = paymentGatewayRouter.capture(payment.getMethod(), paymentId);

            if(captureResult instanceof PaymentResult.Success captureSuccess) {
                paymentTransitionService.apply(payment, PaymentEvent.CAPTURE_SUCCESS);
                payment.setCapturedAt(LocalDateTime.now());
                orderRecord.setOrderStatus(OrderStatus.PAID);
                log.info("Payment captured, paymentID: {}", paymentId);
            } else if(captureResult instanceof PaymentResult.Failure captureFailure) {
                paymentTransitionService.apply(payment, PaymentEvent.CAPTURE_FAILURE);
                payment.setErrorCode(captureFailure.errorCode());
                payment.setErrorDescription(captureFailure.errorDescription());
                log.warn("Payment capture failed, paymentID: {}, errorCode: {}, errorDescription: {}", paymentId, captureFailure.errorCode(), captureFailure.errorDescription());
            }
        } else {
            paymentTransitionService.apply(payment, PaymentEvent.AUTHORIZE_FAILURE);
            payment.setErrorCode(errorCode);
            payment.setErrorDescription(errorDescription);
            log.warn("Payment authorization failed, paymentID: {}, errorCode: {}, errorDescription: {}", paymentId, errorCode, errorDescription);
        }
        paymentRepository.save(payment);
        orderRepository.save(orderRecord);
    }
}

// open for extension
// closed for modification












