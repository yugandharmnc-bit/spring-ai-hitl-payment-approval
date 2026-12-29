package com.example.paymentapproval.service;

import com.example.paymentapproval.domain.AuditLog;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class PaymentAuditService{
    private final AuditLogRepository repository;private final ObjectMapper mapper;
    public PaymentAuditService(AuditLogRepository repository,ObjectMapper mapper){this.repository=repository;this.mapper=mapper;}
    public void record(UUID paymentId,String actor,String event,Map<String,?> details){
        try{repository.save(new AuditLog(paymentId,actor,event,mapper.writeValueAsString(details)));}
        catch(JsonProcessingException ex){throw new IllegalStateException("Could not serialize audit event",ex);}
    }
}
