package com.cohort.razorpay.payment.statemachine;

import com.cohort.razorpay.common.enums.PaymentActor;
import com.cohort.razorpay.common.enums.PaymentEvent;
import com.cohort.razorpay.common.enums.PaymentStatus;
import com.cohort.razorpay.payment.entity.Payment;
import com.cohort.razorpay.payment.entity.PaymentTransitionLog;
import com.cohort.razorpay.payment.repository.PaymentTransitionLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PaymentTransitionService {
    private final PaymentTransitionLogRepository paymentTransitionLogRepository;
    private final PaymentStateMachine paymentStateMachine;

    public PaymentStatus apply (Payment payment, PaymentEvent event) {
        PaymentStatus next = paymentStateMachine.transition(payment.getStatus(), event);
        payment.setStatus(next);
        PaymentTransitionLog log = PaymentTransitionLog.builder()
                .payment(payment)
                .fromStatus(payment.getStatus())
                .toStatus(next)
                .event(event)
                .actor(PaymentActor.valueOf("SYSTEM")) // TODO: fetch merchant context to identify the actor
                .occurredAt(LocalDateTime.now())
                .build();

        paymentTransitionLogRepository.save(log);
        return next;
    }
}
