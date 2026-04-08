package com.example.Accuware.service;

import com.example.Accuware.dto.SupplierRequestDTO;
import com.example.Accuware.dto.SupplierResponseDTO;
import com.example.Accuware.entity.Supplier;
import com.example.Accuware.entity.Firm;
import com.example.Accuware.entity.FirmSupplier;
import com.example.Accuware.entity.FirmSupplierId;
import com.example.Accuware.entity.Staff;
import com.example.Accuware.exception.ResourceNotFoundException;
import com.example.Accuware.exception.UnauthorizedAccessException;
import com.example.Accuware.repository.SupplierRepository;
import com.example.Accuware.repository.FirmSupplierRepository;
import com.example.Accuware.repository.FirmRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

// service/SupplierService.java
@Service
@RequiredArgsConstructor
public class SupplierService {

    private final SupplierRepository supplierRepository;
    private final FirmSupplierRepository firmSupplierRepository;
    private final FirmRepository firmRepository;
    private final StaffService staffService;

    public SupplierResponseDTO addSupplierToFirm(
            SupplierRequestDTO dto, Integer firmId) {
        Staff staff = staffService.verifyAndGetCurrentStaff(firmId);
        Firm firm = firmRepository.findById(firmId)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Firm not found: " + firmId));

        Supplier supplier = new Supplier();
        mapToEntity(dto, supplier);
        supplier = supplierRepository.save(supplier);

        FirmSupplierId fsId = new FirmSupplierId();
        fsId.setFirmId(firmId);
        fsId.setSupplierId(supplier.getSupplierId());

        FirmSupplier fs = new FirmSupplier();
        fs.setId(fsId);
        fs.setFirm(firm);
        fs.setSupplier(supplier);
        fs.setAddedBy(staff);
        fs.setActive(true);
        firmSupplierRepository.save(fs);

        return toResponse(supplier);
    }

    public SupplierResponseDTO getById(Integer supplierId, Integer firmId) {
        staffService.verifyAndGetCurrentStaff(firmId);
        firmSupplierRepository.findByFirmIdAndSupplierId(firmId, supplierId)
            .orElseThrow(() -> new UnauthorizedAccessException(
                "Supplier does not belong to your firm"));
        return supplierRepository.findById(supplierId)
            .map(this::toResponse)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Supplier not found: " + supplierId));
    }

    public List<SupplierResponseDTO> getByFirm(Integer firmId) {
        staffService.verifyAndGetCurrentStaff(firmId);
        return firmSupplierRepository.findActiveByFirmId(firmId)
            .stream()
            .map(fs -> toResponse(fs.getSupplier()))
            .toList();
    }

    public SupplierResponseDTO updateSupplier(
            Integer supplierId, SupplierRequestDTO dto, Integer firmId) {
        staffService.verifyAndGetCurrentStaff(firmId);
        firmSupplierRepository.findByFirmIdAndSupplierId(firmId, supplierId)
            .orElseThrow(() -> new UnauthorizedAccessException(
                "Supplier does not belong to your firm"));
        Supplier supplier = supplierRepository.findById(supplierId)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Supplier not found: " + supplierId));
        mapToEntity(dto, supplier);
        return toResponse(supplierRepository.save(supplier));
    }

    public void deactivateSupplier(Integer supplierId, Integer firmId) {
        staffService.verifyAndGetCurrentStaff(firmId);
        FirmSupplier fs = firmSupplierRepository
            .findByFirmIdAndSupplierId(firmId, supplierId)
            .orElseThrow(() -> new UnauthorizedAccessException(
                "Supplier does not belong to your firm"));
        fs.setActive(false);
        firmSupplierRepository.save(fs);
    }

    public List<SupplierResponseDTO> searchByName(String name, Integer firmId) {
        staffService.verifyAndGetCurrentStaff(firmId);
        return firmSupplierRepository.findActiveByFirmId(firmId)
            .stream()
            .map(fs -> fs.getSupplier())
            .filter(s -> s.getName().toLowerCase()
                .contains(name.toLowerCase()))
            .map(this::toResponse)
            .toList();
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