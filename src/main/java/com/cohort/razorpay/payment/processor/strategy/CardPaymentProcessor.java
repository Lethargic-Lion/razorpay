package com.cohort.razorpay.payment.processor.strategy;

import com.cohort.razorpay.common.util.RandomizerUtil;
import com.cohort.razorpay.payment.processor.PaymentProcessor;
import com.cohort.razorpay.payment.processor.dto.PaymentProcessorRequest;
import com.cohort.razorpay.payment.processor.dto.PaymentProcessorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class CardPaymentProcessor implements PaymentProcessor {

    public static final String PAN_CARD_DECLINED = "4000000000000002";
    public static final String PAN_CARD_EXPIRED = "4000000000000069";

    @Override
    public PaymentProcessorResponse charge(PaymentProcessorRequest request) {

        String pan = request.pan();
        if (pan.equals(PAN_CARD_DECLINED)) {
            log.warn("Card has been declined");
            return new PaymentProcessorResponse.Failure("CARD_DECLINED", "Card has been declined by bank");
        }
        if (pan.equals(PAN_CARD_EXPIRED)) {
            log.warn("PAN Card has expired");
            return new PaymentProcessorResponse.Failure("CARD_EXPIRED", "Card has expired");
        }
        log.info("Card charge initiated");
        String processorReference = "CARD_PROCESSOR_" + RandomizerUtil.randomBase64(16);
        return new PaymentProcessorResponse.Pending(processorReference);
    }
}
