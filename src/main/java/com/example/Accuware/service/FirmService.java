package com.example.Accuware.service;

import com.example.Accuware.dto.FirmRequestDTO;
import com.example.Accuware.dto.FirmResponseDTO;
import com.example.Accuware.entity.Firm;
import com.example.Accuware.exception.ResourceNotFoundException;
import com.example.Accuware.repository.FirmRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

// service/FirmService.java
@Service
@RequiredArgsConstructor
public class FirmService {

    private final FirmRepository firmRepository;

    public FirmResponseDTO addFirm(FirmRequestDTO dto) {
        Firm firm = new Firm();
        mapToEntity(dto, firm);
        return toResponse(firmRepository.save(firm));
    }

    public FirmResponseDTO updateFirm(Integer firmId, FirmRequestDTO dto) {
        Firm firm = firmRepository.findById(firmId)
                .orElseThrow(() -> new ResourceNotFoundException("Firm not found: " + firmId));
        mapToEntity(dto, firm);
        return toResponse(firmRepository.save(firm));
    }

    public void deactivateFirm(Integer firmId) {
        if (!firmRepository.existsById(firmId)) {
            throw new ResourceNotFoundException("Firm not found: " + firmId);
        }
        // soft delete — in a real system add an 'active' flag to Firm
        // for now we just delete
        firmRepository.deleteById(firmId);
    }

    public FirmResponseDTO getById(Integer firmId) {
        return firmRepository.findById(firmId)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Firm not found: " + firmId));
    }

    public List<FirmResponseDTO> searchByName(String name) {
        return firmRepository.findByNameContainingIgnoreCase(name)
                .stream().map(this::toResponse).toList();
    }

    public List<FirmResponseDTO> getAll() {
        return firmRepository.findAll()
                .stream().map(this::toResponse).toList();
    }

    private void mapToEntity(FirmRequestDTO dto, Firm firm) {
        firm.setName(dto.getName());
        firm.setGstin(dto.getGstin());
        firm.setPan(dto.getPan());
        firm.setPhone(dto.getPhone());
        firm.setEmail(dto.getEmail());
        firm.setAddress(dto.getAddress());
    }

    private FirmResponseDTO toResponse(Firm f) {
        return new FirmResponseDTO(
                f.getFirmId(), f.getName(), f.getGstin(),
                f.getPan(), f.getPhone(), f.getEmail(), f.getAddress()
        );
    }
}
