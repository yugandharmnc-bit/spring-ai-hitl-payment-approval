package com.example.paymentapproval.service;
import com.example.paymentapproval.domain.WorkflowState;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
public interface WorkflowStateRepository extends JpaRepository<WorkflowState,UUID>{WorkflowState findByPayment_Id(UUID paymentId);}
