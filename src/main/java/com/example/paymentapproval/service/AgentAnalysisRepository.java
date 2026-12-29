package com.example.paymentapproval.service;
import com.example.paymentapproval.domain.AgentAnalysis;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
public interface AgentAnalysisRepository extends JpaRepository<AgentAnalysis,UUID>{List<AgentAnalysis> findByPayment_IdOrderByCreatedAtAsc(UUID paymentId);}
