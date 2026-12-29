package com.example.paymentapproval.api;

import com.example.paymentapproval.domain.AdditionalInformation;
import com.example.paymentapproval.domain.PaymentAnalysisView;
import com.example.paymentapproval.domain.PaymentRequestInput;
import com.example.paymentapproval.domain.PaymentView;
import com.example.paymentapproval.service.PaymentApplicationService;
import com.example.paymentapproval.service.ApprovalWorkflowService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController @RequestMapping("/api/payments")
public class PaymentController{
    private final PaymentApplicationService service;private final ApprovalWorkflowService approvals;
    public PaymentController(PaymentApplicationService service,ApprovalWorkflowService approvals){this.service=service;this.approvals=approvals;}
    @PostMapping @ResponseStatus(HttpStatus.ACCEPTED)
    public PaymentView submit(@Valid @RequestBody PaymentRequestInput input,Authentication auth){return service.submit(input,auth.getName());}
    @GetMapping("/{paymentId}") public PaymentView get(@PathVariable UUID paymentId,Authentication auth){return service.get(paymentId,auth.getName(),isManager(auth));}
    @GetMapping("/{paymentId}/analysis") public PaymentAnalysisView analysis(@PathVariable UUID paymentId,Authentication auth){return service.analysis(paymentId,auth.getName(),isManager(auth));}
    @GetMapping("/{paymentId}/audit") public List<com.example.paymentapproval.domain.AuditLog> audit(@PathVariable UUID paymentId,Authentication auth){return service.audit(paymentId,auth.getName(),isManager(auth));}
    @PostMapping("/{paymentId}/resume") public PaymentView resume(@PathVariable UUID paymentId,@Valid @RequestBody AdditionalInformation information,Authentication auth){
        return approvals.resume(paymentId,auth.getName(),information);
    }
    private static boolean isManager(Authentication auth){return auth.getAuthorities().stream().map(GrantedAuthority::getAuthority).anyMatch("ROLE_MANAGER"::equals);}
}
