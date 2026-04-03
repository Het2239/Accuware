package com.example.Accuware.service;

import com.example.Accuware.dto.InstallmentRequestDTO;
import com.example.Accuware.dto.InstallmentResponseDTO;
import com.example.Accuware.dto.PaymentRequestDTO;
import com.example.Accuware.dto.PaymentResponseDTO;
import com.example.Accuware.entity.Payment;
import com.example.Accuware.entity.PaymentInstallment;
import com.example.Accuware.repository.PaymentInstallmentRepository;
import com.example.Accuware.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

// service/PaymentService.java
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final PaymentInstallmentRepository installmentRepository;

    // called internally when purchase/sale is created with payment
    public Payment createPayment(PaymentRequestDTO dto) {
        Payment payment = new Payment();
        payment.setTotalAmount(dto.getTotalAmount());
        payment.setAmountPaid(BigDecimal.ZERO);
        payment.setStatus("pending");
        payment.setPaymentMode(dto.getPaymentMode());
        payment.setDueDate(dto.getDueDate());
        payment.setIssueDate(LocalDate.now());
        payment.setDescription(dto.getDescription());
        payment.setPayerType(dto.getPayerType());
        payment.setPayeeType(dto.getPayeeType());
        Payment saved = paymentRepository.save(payment);

        // create installments if mode is installment
        if ("installment".equals(dto.getPaymentMode()) &&
                dto.getInstallments() != null) {
            for (InstallmentRequestDTO i : dto.getInstallments()) {
                PaymentInstallment installment = new PaymentInstallment();
                installment.setPayment(saved);
                installment.setInstallmentNo(i.getInstallmentNo());
                installment.setDueDate(i.getDueDate());
                installment.setExpectedAmount(i.getExpectedAmount());
                installment.setStatus("pending");
                installmentRepository.save(installment);
            }
        } else {
            // full payment — create one installment covering total
            PaymentInstallment installment = new PaymentInstallment();
            installment.setPayment(saved);
            installment.setInstallmentNo(1);
            installment.setDueDate(dto.getDueDate() != null ?
                    dto.getDueDate() : LocalDate.now());
            installment.setExpectedAmount(dto.getTotalAmount());
            installment.setStatus("pending");
            installmentRepository.save(installment);
        }
        return saved;
    }

    public PaymentResponseDTO toResponse(Payment p) {
        List<InstallmentResponseDTO> installments = installmentRepository
                .findByPaymentId(p.getPaymentId())
                .stream()
                .map(i -> new InstallmentResponseDTO(
                        i.getInstallmentId(), i.getInstallmentNo(),
                        i.getDueDate(), i.getExpectedAmount(), i.getStatus()
                )).toList();

        return new PaymentResponseDTO(
                p.getPaymentId(), p.getTotalAmount(), p.getAmountPaid(),
                p.getStatus(), p.getPaymentMode(), p.getDueDate(),
                p.getIssueDate(), p.getDescription(),
                p.getPayerType(), p.getPayeeType(), installments
        );
    }

    public void cancelPayment(Integer paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found: " + paymentId));
        payment.setStatus("cancelled");
        paymentRepository.save(payment);
    }

    public List<PaymentResponseDTO> getOverdue() {
        return paymentRepository.findOverduePayments(LocalDate.now())
                .stream().map(this::toResponse).toList();
    }

    public List<PaymentResponseDTO> getOutstanding() {
        return paymentRepository.findAllWithOutstandingBalance()
                .stream().map(this::toResponse).toList();
    }
    public Payment getById(Integer paymentId) {
        return paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found: " + paymentId));
    }
}
