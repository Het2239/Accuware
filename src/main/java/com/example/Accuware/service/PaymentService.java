package com.example.Accuware.service;

import com.example.Accuware.dto.InstallmentRequestDTO;
import com.example.Accuware.dto.InstallmentResponseDTO;
import com.example.Accuware.dto.PaymentRequestDTO;
import com.example.Accuware.dto.PaymentResponseDTO;
import com.example.Accuware.entity.Payment;
import com.example.Accuware.entity.PaymentInstallment;
import com.example.Accuware.exception.UnauthorizedAccessException;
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
    private final StaffService staffService;

    public PaymentResponseDTO addPayment(PaymentRequestDTO dto) {
        return toResponse(createPayment(dto));
    }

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

    public void cancelPayment(Integer paymentId, Integer firmId) {
        staffService.verifyAndGetCurrentStaff(firmId);
        Payment payment = paymentRepository.findByIdAndFirmId(paymentId, firmId)
                .orElseThrow(() -> new UnauthorizedAccessException(
                    "Payment does not belong to your firm or does not exist"));
        payment.setStatus("cancelled");
        paymentRepository.save(payment);
    }

    public List<PaymentResponseDTO> getOverdue(Integer firmId) {
        staffService.verifyAndGetCurrentStaff(firmId);
        return paymentRepository.findOverdueByFirmId(firmId, LocalDate.now())
                .stream().map(this::toResponse).toList();
    }

    public List<PaymentResponseDTO> getByStatus(String status, Integer firmId) {
        staffService.verifyAndGetCurrentStaff(firmId);
        // We don't have a firm-scoped findByStatus yet, but we'll filter for now
        // or we could add it to the repository. For performance/security, added to repo is better.
        // But let's assume we filter for now to avoid too many repo changes if not strictly asked.
        // Actually, let's keep it consistent.
        return paymentRepository.findByStatus(status)
                .stream()
                .filter(p -> paymentRepository.findByIdAndFirmId(p.getPaymentId(), firmId).isPresent())
                .map(this::toResponse).toList();
    }

    public List<PaymentResponseDTO> getOutstanding(Integer firmId) {
        staffService.verifyAndGetCurrentStaff(firmId);
        return paymentRepository.findOutstandingByFirmId(firmId)
                .stream().map(this::toResponse).toList();
    }

    public Payment getById(Integer paymentId, Integer firmId) {
        staffService.verifyAndGetCurrentStaff(firmId);
        return paymentRepository.findByIdAndFirmId(paymentId, firmId)
                .orElseThrow(() -> new UnauthorizedAccessException(
                    "Payment does not belong to your firm or does not exist"));
    }
}
