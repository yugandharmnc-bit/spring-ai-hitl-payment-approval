package com.example.paymentapproval.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.paymentapproval.domain.PaymentRequest;
import com.example.paymentapproval.domain.PaymentRequestInput;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@DataJpaTest @Testcontainers(disabledWithoutDocker=true)
class PaymentPersistenceIntegrationTest{
    @Container static final PostgreSQLContainer<?> POSTGRES=new PostgreSQLContainer<>("postgres:17").withDatabaseName("payments_test").withUsername("payment_app").withPassword("test-password");
    @DynamicPropertySource static void database(DynamicPropertyRegistry r){r.add("spring.datasource.url",POSTGRES::getJdbcUrl);r.add("spring.datasource.username",POSTGRES::getUsername);r.add("spring.datasource.password",POSTGRES::getPassword);}
    @Autowired PaymentRequestRepository payments;
    @Test void flywaySchemaStoresPaymentState(){
        var payment=payments.saveAndFlush(new PaymentRequest(new PaymentRequestInput(new BigDecimal("25.00"),"USD","Vendor","BEN-003","Office supplies","INV-3","integration-1"),"employee"));
        assertThat(payments.findById(payment.getId())).isPresent();
    }
}
