package com.example.paymentapproval.service;
import com.example.paymentapproval.domain.PaymentRequest;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
public interface PaymentRequestRepository extends JpaRepository<PaymentRequest,UUID>{
    @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select p from PaymentRequest p where p.id=:id") Optional<PaymentRequest> findForUpdate(@Param("id") UUID id);
    List<PaymentRequest> findTop5ByBeneficiaryReferenceAndIdNotOrderByCreatedAtDesc(String beneficiaryReference,UUID id);
}
