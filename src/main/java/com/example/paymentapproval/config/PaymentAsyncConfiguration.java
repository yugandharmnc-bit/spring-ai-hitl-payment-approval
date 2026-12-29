package com.example.paymentapproval.config;

import org.slf4j.MDC;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@Configuration @EnableConfigurationProperties(PaymentWorkflowProperties.class)
public class PaymentAsyncConfiguration {
    @Bean(name="paymentAgentExecutor")
    ThreadPoolTaskExecutor paymentAgentExecutor(PaymentWorkflowProperties properties){
        var executor=new ThreadPoolTaskExecutor(); executor.setCorePoolSize(properties.getPoolSize()); executor.setMaxPoolSize(properties.getPoolSize());
        executor.setQueueCapacity(30); executor.setThreadNamePrefix("payment-agent-"); executor.setWaitForTasksToCompleteOnShutdown(true); executor.setAwaitTerminationSeconds(20);
        executor.setTaskDecorator(task->{var context=MDC.getCopyOfContextMap();return ()->{if(context==null)MDC.clear();else MDC.setContextMap(context);try{task.run();}finally{MDC.clear();}};});
        return executor;
    }
}
