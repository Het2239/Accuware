package com.example.Accuware.service;

import com.example.Accuware.dto.ProductRequestDTO;
import com.example.Accuware.dto.ProductResponseDTO;
import com.example.Accuware.entity.*;
import com.example.Accuware.exception.ResourceNotFoundException;
import com.example.Accuware.exception.UnauthorizedAccessException;
import com.example.Accuware.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

// service/ProductService.java
@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final FirmProductRepository firmProductRepository;
    private final FirmRepository firmRepository;
    private final StaffService staffService;

    public ProductResponseDTO addProductToFirm(ProductRequestDTO dto, Integer firmId) {
        Staff staff = staffService.verifyAndGetCurrentStaff(firmId);
        Firm firm = firmRepository.findById(firmId)
                .orElseThrow(() -> new ResourceNotFoundException("Firm not found: " + firmId));
        Category category = categoryRepository.findById(dto.getCatId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + dto.getCatId()));

        Product product = new Product();
        product.setName(dto.getName());
        product.setBrand(dto.getBrand());
        product.setHsnCode(dto.getHsnCode());
        product.setUnit(dto.getUnit());
        product.setCategory(category);
        product = productRepository.save(product);

        FirmProductId fpId = new FirmProductId();
        fpId.setFirmId(firmId);
        fpId.setPid(product.getPid());

        FirmProduct fp = new FirmProduct();
        fp.setId(fpId);
        fp.setFirm(firm);
        fp.setProduct(product);
        fp.setAddedBy(staff);
        fp.setActive(true);
        firmProductRepository.save(fp);

        return toResponse(product);
    }

    public ProductResponseDTO updateProduct(Integer pid, ProductRequestDTO dto, Integer firmId) {
        staffService.verifyAndGetCurrentStaff(firmId);
        firmProductRepository.findByFirmIdAndPid(firmId, pid)
                .orElseThrow(() -> new UnauthorizedAccessException("Product does not belong to your firm"));
        
        Product product = productRepository.findById(pid)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + pid));
        Category category = categoryRepository.findById(dto.getCatId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + dto.getCatId()));
        
        product.setName(dto.getName());
        product.setBrand(dto.getBrand());
        product.setHsnCode(dto.getHsnCode());
        product.setUnit(dto.getUnit());
        product.setCategory(category);
        return toResponse(productRepository.save(product));
    }

    public void deactivateProduct(Integer pid, Integer firmId) {
        staffService.verifyAndGetCurrentStaff(firmId);
        FirmProduct fp = firmProductRepository.findByFirmIdAndPid(firmId, pid)
                .orElseThrow(() -> new UnauthorizedAccessException("Product does not belong to your firm"));
        fp.setActive(false);
        firmProductRepository.save(fp);
    }

    public ProductResponseDTO getById(Integer pid, Integer firmId) {
        staffService.verifyAndGetCurrentStaff(firmId);
        firmProductRepository.findByFirmIdAndPid(firmId, pid)
                .orElseThrow(() -> new UnauthorizedAccessException("Product does not belong to your firm"));
        return productRepository.findById(pid)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + pid));
    }

    public List<ProductResponseDTO> getByFirm(Integer firmId) {
        staffService.verifyAndGetCurrentStaff(firmId);
        return firmProductRepository.findActiveByFirmId(firmId)
                .stream()
                .map(fp -> toResponse(fp.getProduct()))
                .toList();
    }

    public List<ProductResponseDTO> searchByName(String name, Integer firmId) {
        staffService.verifyAndGetCurrentStaff(firmId);
        return firmProductRepository.findActiveByFirmId(firmId)
                .stream()
                .map(fp -> fp.getProduct())
                .filter(p -> p.getName().toLowerCase().contains(name.toLowerCase()))
                .map(this::toResponse)
                .toList();
    }

    public List<ProductResponseDTO> getByCategory(Integer catId, Integer firmId) {
        staffService.verifyAndGetCurrentStaff(firmId);
        return firmProductRepository.findActiveByFirmId(firmId)
                .stream()
                .map(fp -> fp.getProduct())
                .filter(p -> p.getCategory().getCatId().equals(catId))
                .map(this::toResponse)
                .toList();
    }

    private ProductResponseDTO toResponse(Product p) {
        return new ProductResponseDTO(
                p.getPid(), p.getName(), p.getBrand(),
                p.getHsnCode(), p.getUnit(),
                p.getCategory().getCatId(), p.getCategory().getName()
        );
    }
}
