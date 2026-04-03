package com.example.Accuware.service;

import com.example.Accuware.dto.SupplierRequestDTO;
import com.example.Accuware.dto.SupplierResponseDTO;
import com.example.Accuware.entity.Supplier;
import com.example.Accuware.repository.SupplierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

// service/SupplierService.java
@Service
@RequiredArgsConstructor
public class SupplierService {

    private final SupplierRepository supplierRepository;

    public SupplierResponseDTO addSupplier(SupplierRequestDTO dto) {
        Supplier supplier = new Supplier();
        mapToEntity(dto, supplier);
        return toResponse(supplierRepository.save(supplier));
    }

    public SupplierResponseDTO updateSupplier(Integer supplierId, SupplierRequestDTO dto) {
        Supplier supplier = supplierRepository.findById(supplierId)
                .orElseThrow(() -> new RuntimeException("Supplier not found: " + supplierId));
        mapToEntity(dto, supplier);
        return toResponse(supplierRepository.save(supplier));
    }

    public void deactivateSupplier(Integer supplierId) {
        if (!supplierRepository.existsById(supplierId)) {
            throw new RuntimeException("Supplier not found: " + supplierId);
        }
        supplierRepository.deleteById(supplierId);
    }

    public SupplierResponseDTO getById(Integer supplierId) {
        return supplierRepository.findById(supplierId)
                .map(this::toResponse)
                .orElseThrow(() -> new RuntimeException("Supplier not found: " + supplierId));
    }

    public  List<SupplierResponseDTO> searchByName(String name) {
        return supplierRepository.findByNameContainingIgnoreCase(name)
                .stream().map(this::toResponse).toList();
    }

    public List<SupplierResponseDTO> getAll() {
        return supplierRepository.findAll()
                .stream().map(this::toResponse).toList();
    }

    private void mapToEntity(SupplierRequestDTO dto, Supplier supplier) {
        supplier.setName(dto.getName());
        supplier.setPhone(dto.getPhone());
        supplier.setEmail(dto.getEmail());
        supplier.setAddress(dto.getAddress());
        supplier.setGstin(dto.getGstin());
    }

    private SupplierResponseDTO toResponse(Supplier s) {
        return new SupplierResponseDTO(
                s.getSupplierId(), s.getName(), s.getPhone(),
                s.getEmail(), s.getAddress(), s.getGstin()
        );
    }
}