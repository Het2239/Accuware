package com.example.Accuware.service;

import com.example.Accuware.dto.TransactionRequestDTO;
import com.example.Accuware.dto.TransactionResponseDTO;
import com.example.Accuware.entity.Payment;
import com.example.Accuware.entity.PaymentInstallment;
import com.example.Accuware.entity.Staff;
import com.example.Accuware.entity.Transaction;
import com.example.Accuware.exception.BusinessException;
import com.example.Accuware.exception.ResourceNotFoundException;
import com.example.Accuware.exception.UnauthorizedAccessException;
import com.example.Accuware.repository.PaymentInstallmentRepository;
import com.example.Accuware.repository.PaymentMethodRepository;
import com.example.Accuware.repository.PaymentRepository;
import com.example.Accuware.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;

// service/TransactionService.java
@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentInstallmentRepository installmentRepository;
    private final PaymentMethodRepository paymentMethodRepository;
    private final StaffService staffService;

    public TransactionResponseDTO addTransaction(
            TransactionRequestDTO dto, Integer firmId) {

        // verify staff belongs to firm — also derives staffId from JWT
        Staff staff = staffService.verifyAndGetCurrentStaff(firmId);

        // verify the payment belongs to this firm
        Payment payment = paymentRepository
            .findByIdAndFirmId(dto.getPaymentId(), firmId)
            .orElseThrow(() -> new UnauthorizedAccessException(
                "Payment does not belong to your firm or does not exist"));

        if ("cancelled".equals(payment.getStatus())) {
            throw new BusinessException(
                "Cannot add transaction to a cancelled payment");
        }

        Transaction txn = new Transaction();
        txn.setPayment(payment);
        txn.setStaff(staff);          // always from JWT, never from DTO
        txn.setTxnDate(LocalDate.now());
        txn.setAmount(dto.getAmount());
        txn.setType(dto.getType());
        txn.setExternalRef(dto.getExternalRef());
        txn.setNote(dto.getNote());
        txn.setParticulars(dto.getParticulars());

        if (dto.getInstallmentId() != null) {
            PaymentInstallment installment = installmentRepository
                .findById(dto.getInstallmentId())
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Installment not found: " + dto.getInstallmentId()));
            txn.setInstallment(installment);
            if (dto.getAmount().compareTo(installment.getExpectedAmount()) >= 0) {
                installment.setStatus("paid");
                installmentRepository.save(installment);
            }
        }

        if (dto.getFromMethodId() != null) {
            paymentMethodRepository.findById(dto.getFromMethodId())
                .ifPresent(txn::setFromMethod);
        }

        if (dto.getToMethodId() != null) {
            paymentMethodRepository.findById(dto.getToMethodId())
                .ifPresent(txn::setToMethod);
        }

        Transaction saved = transactionRepository.save(txn);

        BigDecimal newAmountPaid = payment.getAmountPaid().add(dto.getAmount());
        payment.setAmountPaid(newAmountPaid);
        if (newAmountPaid.compareTo(payment.getTotalAmount()) >= 0) {
            payment.setStatus("paid");
        } else if (newAmountPaid.compareTo(BigDecimal.ZERO) > 0) {
            payment.setStatus("partial");
        }
        paymentRepository.save(payment);

        return toResponse(saved);
    }

    private TransactionResponseDTO toResponse(Transaction t) {
        return new TransactionResponseDTO(
                t.getTxnId(),
                t.getPayment().getPaymentId(),
                t.getInstallment() != null ? t.getInstallment().getInstallmentId() : null,
                t.getStaff().getStaffId(),
                t.getStaff().getName(),
                t.getFromMethod() != null ? t.getFromMethod().getMethodId() : null,
                t.getToMethod() != null ? t.getToMethod().getMethodId() : null,
                t.getTxnDate(),
                t.getAmount(),
                t.getType(),
                t.getExternalRef(),
                t.getNote(),
                t.getParticulars()
        );
    }
}
