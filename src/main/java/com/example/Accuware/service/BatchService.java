package com.example.Accuware.service;

import com.example.Accuware.dto.BatchRequestDTO;
import com.example.Accuware.dto.BatchResponseDTO;
import com.example.Accuware.entity.Batch;
import com.example.Accuware.entity.Product;
import com.example.Accuware.repository.BatchRepository;
import com.example.Accuware.exception.ResourceNotFoundException;
import com.example.Accuware.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

// service/BatchService.java
@Service
@RequiredArgsConstructor
public class BatchService {

    private final BatchRepository batchRepository;
    private final ProductRepository productRepository;

    public BatchResponseDTO addBatch(BatchRequestDTO dto) {
        Product product = productRepository.findById(dto.getPid())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + dto.getPid()));
        Batch batch = new Batch();
        mapToEntity(dto, batch, product);
        return toResponse(batchRepository.save(batch));
    }

    // only for correcting data entry mistakes — not for price changes
    public BatchResponseDTO correctBatch(Integer batchId, BatchRequestDTO dto) {
        Batch batch = batchRepository.findById(batchId)
                .orElseThrow(() -> new ResourceNotFoundException("Batch not found: " + batchId));
        Product product = productRepository.findById(dto.getPid())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + dto.getPid()));
        mapToEntity(dto, batch, product);
        return toResponse(batchRepository.save(batch));
    }

    public BatchResponseDTO getById(Integer batchId) {
        return batchRepository.findById(batchId)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Batch not found: " + batchId));
    }

    public List<BatchResponseDTO> getByProduct(Integer pid) {
        return batchRepository.findByProductPid(pid)
                .stream().map(this::toResponse).toList();
    }

    public List<BatchResponseDTO> getActiveBatches() {
        return batchRepository.findByExpiryDateAfter(LocalDate.now())
                .stream().map(this::toResponse).toList();
    }

    public List<BatchResponseDTO> getExpiredBatches() {
        return batchRepository.findByExpiryDateBefore(LocalDate.now())
                .stream().map(this::toResponse).toList();
    }

    // used internally by purchase service to find or create a batch
    public Batch findOrCreate(BatchRequestDTO dto) {
        Product product = productRepository.findById(dto.getPid())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + dto.getPid()));

        return batchRepository.findAll().stream()
                .filter(b ->
                        b.getProduct().getPid().equals(dto.getPid()) &&
                                b.getExpiryDate().equals(dto.getExpiryDate()) &&
                                b.getMrp().compareTo(dto.getMrp()) == 0 &&
                                b.getPurchasePrice().compareTo(dto.getPurchasePrice()) == 0 &&
                                b.getSellingPrice().compareTo(dto.getSellingPrice()) == 0
                )
                .findFirst()
                .orElseGet(() -> {
                    Batch newBatch = new Batch();
                    mapToEntity(dto, newBatch, product);
                    return batchRepository.save(newBatch);
                });
    }

    private void mapToEntity(BatchRequestDTO dto, Batch batch, Product product) {
        batch.setProduct(product);
        batch.setExpiryDate(dto.getExpiryDate());
        batch.setMrp(dto.getMrp());
        batch.setWeight(dto.getWeight());
        batch.setPurchasePrice(dto.getPurchasePrice());
        batch.setSellingPrice(dto.getSellingPrice());
    }

    public BatchResponseDTO toResponse(Batch b) {
        return new BatchResponseDTO(
                b.getBatchId(),
                b.getProduct().getPid(),
                b.getProduct().getName(),
                b.getProduct().getBrand(),
                b.getExpiryDate(),
                b.getMrp(),
                b.getWeight(),
                b.getPurchasePrice(),
                b.getSellingPrice()
        );
    }
}
