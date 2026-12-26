package com.cohort.razorpay.payment.processor.strategy;

import com.cohort.razorpay.common.util.RandomizerUtil;
import com.cohort.razorpay.payment.processor.PaymentProcessor;
import com.cohort.razorpay.payment.processor.dto.PaymentProcessorRequest;
import com.cohort.razorpay.payment.processor.dto.PaymentProcessorResponse;
import org.springframework.stereotype.Component;

@Component
public class NetBankingPaymentProcessor implements PaymentProcessor {

    @Override
    public PaymentProcessorResponse charge(PaymentProcessorRequest request) {
        final String BANK_CODE_FAIL = "BANK_CODE_FAIL";
        String bankCode = request.methodDetails().get("bank").toString();

        if(BANK_CODE_FAIL.equals(bankCode))
            return new PaymentProcessorResponse.Failure("BANK_REJECTED",
                    "Bank rejected the transaction registration");

        String processorReference = "NB_PROCESSOR_" + RandomizerUtil.randomBase64(16);
//        String redirectRef = "http://REDIRECT_BANK.com/"+processorReference;

        return new PaymentProcessorResponse.Pending(processorReference);
    }
}
