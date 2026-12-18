package com.kpmg.PaymentService.service;

import com.kpmg.PaymentService.dto.PaymentRequest;
import com.kpmg.PaymentService.dto.PaymentResponse;
import com.kpmg.PaymentService.entity.Payment;
import com.kpmg.PaymentService.entity.PaymentStatus;
import com.kpmg.PaymentService.exception.ResourceNotFoundException;
import com.kpmg.PaymentService.repository.PaymentRepository;

import java.math.BigDecimal;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentService {
	
	private static final BigDecimal MAX_APPROVAL_LIMIT=new BigDecimal("5000.00");

	@Autowired
    private PaymentRepository paymentRepository;

    @Transactional
    public PaymentResponse authorizePayment(PaymentRequest request) throws Exception {

    	// 1. Idempotency check for retries from order service or Spring Batch
    	
        Optional<Payment> Payment =paymentRepository.findByOrderId(request.orderId());
                        

        if (Payment.isPresent()) {
  
           return preparePaymentResponse(Payment.get());
        }

        
        // 2. Authorization decision Rule
        
        PaymentStatus paymentStatus=request.amount().compareTo(MAX_APPROVAL_LIMIT) > 0?PaymentStatus.REJECTED:PaymentStatus.APPROVED;
        
        Payment payment = new Payment();
        payment.setOrderId(request.orderId());
        payment.setAmount(request.amount());
        payment.setPaymentStatus(paymentStatus);

        try {
        	
        	Payment saved = paymentRepository.saveAndFlush(payment);
        	
        	return preparePaymentResponse(saved);
        	
        }catch(DataIntegrityViolationException ex) {
        	
        	Optional<Payment> existingPayment =paymentRepository.findByOrderId(request.orderId());

            if (existingPayment.isPresent()) {
                return preparePaymentResponse(existingPayment.get());
            }else {
            	throw new Exception(ex.getMessage());
            }
        }
    }

    
    public PaymentResponse getPaymentById(Long id) {

    	try {
    		return preparePaymentResponse(paymentRepository.findById(id).get());
    	}catch(Exception ex) {
    		throw new ResourceNotFoundException("Payment not found");
    	}
    }

    public PaymentResponse getPaymentByOrderId(Long orderId) {

    	try {
    		return preparePaymentResponse(paymentRepository.findByOrderId(orderId).get());
    	}catch(Exception ex) {
    		throw new ResourceNotFoundException("Payment not found");
    	}
    }
    
    
    public PaymentResponse preparePaymentResponse(Payment payment) {
    	
    	return new PaymentResponse(
    			payment.getId(),
    			payment.getOrderId(),
    			payment.getAmount(),
    			payment.getPaymentStatus(),
    			payment.getCreatedAt()
        );
	}
}
