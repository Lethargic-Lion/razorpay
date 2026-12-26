package com.cohort.razorpay.payment.processor.strategy;

import com.cohort.razorpay.common.util.RandomizerUtil;
import com.cohort.razorpay.payment.processor.PaymentProcessor;
import com.cohort.razorpay.payment.processor.dto.PaymentProcessorRequest;
import com.cohort.razorpay.payment.processor.dto.PaymentProcessorResponse;
import org.springframework.stereotype.Component;

@Component
public class UpiPaymentProcessor implements PaymentProcessor {

    @Override
    public PaymentProcessorResponse charge(PaymentProcessorRequest request) {
        final String VPA_CODE_FAIL = "fail@okaxis";
        String bankCode = request.methodDetails().get("vpa").toString();

        // Simulate a failure scenario for a specific VPA code
        if(VPA_CODE_FAIL.equals(bankCode))
            return new PaymentProcessorResponse.Failure("UPI_REJECTED",
                    "UPI rejected the transaction registration");

        String processorReference = "UPI_PROCESSOR_" + RandomizerUtil.randomBase64(16);
//        String bankReference = "BANK_REF_"+RandomizerUtil.randomBase64(16);

        return new PaymentProcessorResponse.Pending(processorReference);
    }
}
