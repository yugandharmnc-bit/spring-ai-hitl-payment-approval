package com.example.paymentapproval.service;
import com.example.paymentapproval.domain.AuditLog;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
public interface AuditLogRepository extends JpaRepository<AuditLog,UUID>{List<AuditLog> findByPaymentIdOrderByOccurredAtAsc(UUID paymentId);}
