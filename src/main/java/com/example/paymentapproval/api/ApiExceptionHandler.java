package com.example.paymentapproval.api;

import com.example.paymentapproval.service.ApprovalWorkflowService.ApprovalNotFoundException;
import com.example.paymentapproval.service.ApprovalWorkflowService.WorkflowConflictException;
import com.example.paymentapproval.service.PaymentApplicationService.PaymentNotFoundException;
import jakarta.validation.ConstraintViolationException;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler{
    public record ErrorResponse(Instant timestamp,int status,String error,String message,Map<String,String> fieldErrors){}
    @ExceptionHandler({PaymentNotFoundException.class,ApprovalNotFoundException.class}) ResponseEntity<ErrorResponse> missing(RuntimeException ex){return response(HttpStatus.NOT_FOUND,ex.getMessage(),Map.of());}
    @ExceptionHandler(WorkflowConflictException.class) ResponseEntity<ErrorResponse> conflict(WorkflowConflictException ex){return response(HttpStatus.CONFLICT,ex.getMessage(),Map.of());}
    @ExceptionHandler(AccessDeniedException.class) ResponseEntity<ErrorResponse> forbidden(AccessDeniedException ex){return response(HttpStatus.FORBIDDEN,ex.getMessage(),Map.of());}
    @ExceptionHandler(DataIntegrityViolationException.class) ResponseEntity<ErrorResponse> duplicate(DataIntegrityViolationException ex){return response(HttpStatus.CONFLICT,"A request with this idempotency key already exists or a workflow constraint was violated.",Map.of());}
    @ExceptionHandler(MethodArgumentNotValidException.class) ResponseEntity<ErrorResponse> invalid(MethodArgumentNotValidException ex){
        Map<String,String> fields=new LinkedHashMap<>();ex.getBindingResult().getFieldErrors().forEach(e->fields.putIfAbsent(e.getField(),e.getDefaultMessage()));
        return response(HttpStatus.BAD_REQUEST,"Request validation failed.",fields);}
    @ExceptionHandler({ConstraintViolationException.class,HttpMessageNotReadableException.class}) ResponseEntity<ErrorResponse> malformed(Exception ex){return response(HttpStatus.BAD_REQUEST,"Request is invalid or malformed.",Map.of());}
    private ResponseEntity<ErrorResponse> response(HttpStatus status,String message,Map<String,String> fields){return ResponseEntity.status(status).body(new ErrorResponse(Instant.now(),status.value(),status.getReasonPhrase(),message,fields));}
}
