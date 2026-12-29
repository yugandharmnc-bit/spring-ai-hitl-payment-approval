package com.example.paymentapproval.service;
import com.example.paymentapproval.domain.PaymentExecution;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
public interface PaymentExecutionRepository extends JpaRepository<PaymentExecution,UUID>{Optional<PaymentExecution> findByPayment_Id(UUID paymentId);Optional<PaymentExecution> findByIdempotencyKey(String key);}
