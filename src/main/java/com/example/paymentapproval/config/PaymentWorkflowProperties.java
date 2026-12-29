package com.example.paymentapproval.config;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated @ConfigurationProperties(prefix="payment.workflow")
public class PaymentWorkflowProperties {
    @Min(5) @Max(300) private long agentTimeoutSeconds=45;
    @Min(3) @Max(32) private int poolSize=6;
    public long getAgentTimeoutSeconds(){return agentTimeoutSeconds;} public void setAgentTimeoutSeconds(long v){agentTimeoutSeconds=v;}
    public int getPoolSize(){return poolSize;} public void setPoolSize(int v){poolSize=v;}
    public Duration getAgentTimeout(){return Duration.ofSeconds(agentTimeoutSeconds);}
}
