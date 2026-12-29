package com.example.paymentapproval.service;
import com.example.paymentapproval.domain.RiskAssessmentEntity;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
public interface RiskAssessmentRepository extends JpaRepository<RiskAssessmentEntity,UUID>{Optional<RiskAssessmentEntity> findFirstByPayment_IdOrderByCreatedAtDesc(UUID paymentId);}
