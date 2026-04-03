package com.example.Accuware.service;

import com.example.Accuware.dto.PaymentMethodRequestDTO;
import com.example.Accuware.dto.PaymentMethodResponseDTO;
import com.example.Accuware.entity.PaymentMethod;
import com.example.Accuware.repository.PaymentMethodRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

// service/PaymentMethodService.java
@Service
@RequiredArgsConstructor
public class PaymentMethodService {

    private final PaymentMethodRepository paymentMethodRepository;

    public PaymentMethodResponseDTO addMethod(PaymentMethodRequestDTO dto) {
        PaymentMethod method = new PaymentMethod();
        mapToEntity(dto, method);
        method.setActive(true);
        return toResponse(paymentMethodRepository.save(method));
    }

    public PaymentMethodResponseDTO updateMethod(
            Integer methodId, PaymentMethodRequestDTO dto) {
        PaymentMethod method = paymentMethodRepository.findById(methodId)
                .orElseThrow(() -> new RuntimeException("Method not found: " + methodId));
        mapToEntity(dto, method);
        return toResponse(paymentMethodRepository.save(method));
    }

    public PaymentMethodResponseDTO deactivate(Integer methodId) {
        PaymentMethod method = paymentMethodRepository.findById(methodId)
                .orElseThrow(() -> new RuntimeException("Method not found: " + methodId));
        method.setActive(false);
        return toResponse(paymentMethodRepository.save(method));
    }

    public List<PaymentMethodResponseDTO> getByEntity(
            String entityType, Integer entityId) {
        return paymentMethodRepository
                .findByEntityTypeAndEntityId(entityType, entityId)
                .stream().map(this::toResponse).toList();
    }

    public List<PaymentMethodResponseDTO> getActiveByEntity(
            String entityType, Integer entityId) {
        return paymentMethodRepository
                .findByEntityTypeAndEntityIdAndActive(entityType, entityId, true)
                .stream().map(this::toResponse).toList();
    }

    private void mapToEntity(PaymentMethodRequestDTO dto, PaymentMethod method) {
        method.setEntityType(dto.getEntityType());
        method.setEntityId(dto.getEntityId());
        method.setMethodType(dto.getMethodType());
        method.setUpiId(dto.getUpiId());
        method.setAccountNo(dto.getAccountNo());
        method.setIfscCode(dto.getIfscCode());
        method.setBankName(dto.getBankName());
        method.setAccountHolder(dto.getAccountHolder());
        method.setNote(dto.getNote());
    }

    private PaymentMethodResponseDTO toResponse(PaymentMethod m) {
        return new PaymentMethodResponseDTO(
                m.getMethodId(), m.getEntityType(), m.getEntityId(),
                m.getMethodType(), m.getUpiId(), m.getAccountNo(),
                m.getIfscCode(), m.getBankName(), m.getAccountHolder(),
                m.getActive(), m.getNote()
        );
    }
}