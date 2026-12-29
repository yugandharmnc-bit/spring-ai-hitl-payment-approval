package com.example.paymentapproval.service;
import com.example.paymentapproval.domain.ApprovalRequest;
import com.example.paymentapproval.domain.ApprovalStatus;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
public interface ApprovalRequestRepository extends JpaRepository<ApprovalRequest,UUID>{
    List<ApprovalRequest> findByStatusOrderByRequestedAtAsc(ApprovalStatus status);
    Optional<ApprovalRequest> findFirstByPayment_IdAndStatusOrderByRequestedAtDesc(UUID paymentId,ApprovalStatus status);
    @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select a from ApprovalRequest a join fetch a.payment where a.id=:id") Optional<ApprovalRequest> findForUpdate(@Param("id") UUID id);
}
