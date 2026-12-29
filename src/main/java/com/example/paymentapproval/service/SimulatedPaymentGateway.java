package com.example.paymentapproval.service;

import com.example.paymentapproval.domain.PaymentRequest;
import java.util.UUID;
import org.springframework.stereotype.Component;

/** Local fake gateway; no network calls and no real money movement. */
@Component
public class SimulatedPaymentGateway{
    public String transfer(PaymentRequest payment){
        if(payment.getBeneficiaryReference().startsWith("SIMULATE-FAIL"))throw new SimulatedGatewayException("Configured demo gateway failure");
        return "SIM-"+UUID.randomUUID().toString().substring(0,12).toUpperCase();
    }
    public static class SimulatedGatewayException extends RuntimeException{public SimulatedGatewayException(String message){super(message);}}
}
