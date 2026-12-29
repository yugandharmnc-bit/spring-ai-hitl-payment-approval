package com.example.paymentapproval.api;

import com.example.paymentapproval.domain.ApprovalAction;
import com.example.paymentapproval.domain.ApprovalView;
import com.example.paymentapproval.domain.PaymentView;
import com.example.paymentapproval.service.ApprovalWorkflowService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController @RequestMapping("/api/approvals")
public class ApprovalController{
    private final ApprovalWorkflowService service;
    public ApprovalController(ApprovalWorkflowService service){this.service=service;}
    @GetMapping("/pending") public List<ApprovalView> pending(){return service.pending();}
    @PostMapping("/{approvalId}/approve") public PaymentView approve(@PathVariable UUID approvalId,@Valid @RequestBody ApprovalAction action,Authentication auth){return service.approve(approvalId,auth.getName(),action.comments());}
    @PostMapping("/{approvalId}/reject") public PaymentView reject(@PathVariable UUID approvalId,@Valid @RequestBody ApprovalAction action,Authentication auth){return service.reject(approvalId,auth.getName(),action.comments());}
    @PostMapping("/{approvalId}/request-information") public PaymentView requestInformation(@PathVariable UUID approvalId,@Valid @RequestBody ApprovalAction action,Authentication auth){return service.requestInformation(approvalId,auth.getName(),action.comments());}
}
