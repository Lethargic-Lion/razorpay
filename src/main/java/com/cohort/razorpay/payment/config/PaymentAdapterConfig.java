package com.cohort.razorpay.payment.config;

import com.cohort.razorpay.common.enums.PaymentMethod;
import com.cohort.razorpay.payment.gateway.PaymentAdapter;
import com.cohort.razorpay.payment.gateway.adapter.CardPaymentAdapter;
import com.cohort.razorpay.payment.gateway.adapter.NetBankingAdapter;
import com.cohort.razorpay.payment.gateway.adapter.UpiPaymentAdapter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
public class PaymentAdapterConfig {

    @Bean
    public Map<PaymentMethod, PaymentAdapter> paymentAdapterMap() {
        return Map.of(
                PaymentMethod.CARD, new CardPaymentAdapter(),
//                PaymentMethod.NET_BANKING, new NetBankingAdapter(),
                PaymentMethod.UPI, new UpiPaymentAdapter()
        );
    }
}
