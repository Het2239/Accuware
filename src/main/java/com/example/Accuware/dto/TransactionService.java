package com.example.Accuware.dto;

import com.example.Accuware.entity.Payment;
import com.example.Accuware.entity.PaymentInstallment;
import com.example.Accuware.entity.Transaction;
import com.example.Accuware.repository.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

// service/TransactionService.java
@Service
@RequiredArgsConstructor
@Transactional
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentInstallmentRepository installmentRepository;
    private final StaffRepository staffRepository;
    private final PaymentMethodRepository paymentMethodRepository;

    public TransactionResponseDTO addTransaction(TransactionRequestDTO dto) {

        Payment payment = paymentRepository.findById(dto.getPaymentId())
                .orElseThrow(() -> new RuntimeException(
                        "Payment not found: " + dto.getPaymentId()));

        if ("cancelled".equals(payment.getStatus())) {
            throw new RuntimeException("Cannot add transaction to cancelled payment");
        }

        // build transaction
        Transaction txn = new Transaction();
        txn.setPayment(payment);
        txn.setTxnDate(LocalDate.now());
        txn.setAmount(dto.getAmount());
        txn.setType(dto.getType());
        txn.setExternalRef(dto.getExternalRef());
        txn.setNote(dto.getNote());
        txn.setParticulars(dto.getParticulars());

        if (dto.getInstallmentId() != null) {
            PaymentInstallment installment = installmentRepository
                    .findById(dto.getInstallmentId())
                    .orElseThrow(() -> new RuntimeException("Installment not found"));
            txn.setInstallment(installment);

            // mark installment as paid if amount covers it
            if (dto.getAmount().compareTo(installment.getExpectedAmount()) >= 0) {
                installment.setStatus("paid");
                installmentRepository.save(installment);
            }
        }

        if (dto.getStaffId() != null) {
            staffRepository.findById(dto.getStaffId())
                    .ifPresent(txn::setStaff);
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

        // update payment amount_paid
        BigDecimal newAmountPaid = payment.getAmountPaid().add(dto.getAmount());
        payment.setAmountPaid(newAmountPaid);

        // update payment status
        if (newAmountPaid.compareTo(payment.getTotalAmount()) >= 0) {
            payment.setStatus("paid");
        } else if (newAmountPaid.compareTo(BigDecimal.ZERO) > 0) {
            payment.setStatus("partial");
        }
        paymentRepository.save(payment);

        return toResponse(saved);
    }

    public TransactionResponseDTO getById(Integer txnId) {
        return transactionRepository.findById(txnId)
                .map(this::toResponse)
                .orElseThrow(() -> new RuntimeException("Transaction not found: " + txnId));
    }

    public List<TransactionResponseDTO> getByPayment(Integer paymentId) {
        return transactionRepository.findByPaymentId(paymentId)
                .stream().map(this::toResponse).toList();
    }

    public List<TransactionResponseDTO> getByDateRange(LocalDate from, LocalDate to) {
        return transactionRepository.findByTxnDateBetween(from, to)
                .stream().map(this::toResponse).toList();
    }

    private TransactionResponseDTO toResponse(Transaction t) {
        return new TransactionResponseDTO(
                t.getTxnId(),
                t.getPayment().getPaymentId(),
                t.getInstallment() != null ? t.getInstallment().getInstallmentId() : null,
                t.getStaff() != null ? t.getStaff().getStaffId() : null,
                t.getStaff() != null ? t.getStaff().getName() : null,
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
