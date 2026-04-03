package com.example.Accuware.service;

import com.example.Accuware.dto.ProductRequestDTO;
import com.example.Accuware.dto.ProductResponseDTO;
import com.example.Accuware.entity.Category;
import com.example.Accuware.entity.Product;
import com.example.Accuware.repository.CategoryRepository;
import com.example.Accuware.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import java.util.List;
import org.springframework.stereotype.Service;

// service/ProductService.java
@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductResponseDTO addProduct(ProductRequestDTO dto) {
        Category category = categoryRepository.findById(dto.getCatId())
                .orElseThrow(() -> new RuntimeException("Category not found: " + dto.getCatId()));
        Product product = new Product();
        product.setName(dto.getName());
        product.setBrand(dto.getBrand());
        product.setHsnCode(dto.getHsnCode());
        product.setUnit(dto.getUnit());
        product.setCategory(category);
        return toResponse(productRepository.save(product));
    }

    public ProductResponseDTO updateProduct(Integer pid, ProductRequestDTO dto) {
        Product product = productRepository.findById(pid)
                .orElseThrow(() -> new RuntimeException("Product not found: " + pid));
        Category category = categoryRepository.findById(dto.getCatId())
                .orElseThrow(() -> new RuntimeException("Category not found: " + dto.getCatId()));
        product.setName(dto.getName());
        product.setBrand(dto.getBrand());
        product.setHsnCode(dto.getHsnCode());
        product.setUnit(dto.getUnit());
        product.setCategory(category);
        return toResponse(productRepository.save(product));
    }

    public void deleteProduct(Integer pid) {
        if (!productRepository.existsById(pid)) {
            throw new RuntimeException("Product not found: " + pid);
        }
        productRepository.deleteById(pid);
    }

    public ProductResponseDTO getById(Integer pid) {
        return productRepository.findById(pid)
                .map(this::toResponse)
                .orElseThrow(() -> new RuntimeException("Product not found: " + pid));
    }

    public List<ProductResponseDTO> searchByName(String name) {
        return productRepository.findByNameContainingIgnoreCase(name)
                .stream().map(this::toResponse).toList();
    }

    public List<ProductResponseDTO> searchByBrand(String brand) {
        return productRepository.findByBrandContainingIgnoreCase(brand)
                .stream().map(this::toResponse).toList();
    }

    public List<ProductResponseDTO> searchByHsn(String hsnCode) {
        return productRepository.findByHsnCode(hsnCode)
                .stream().map(this::toResponse).toList();
    }

    public List<ProductResponseDTO> getByCategory(Integer catId) {
        return productRepository.findByCategoryId(catId)
                .stream().map(this::toResponse).toList();
    }

    public List<ProductResponseDTO> getAll() {
        return productRepository.findAll()
                .stream().map(this::toResponse).toList();
    }

    private ProductResponseDTO toResponse(Product p) {
        return new ProductResponseDTO(
                p.getPid(), p.getName(), p.getBrand(),
                p.getHsnCode(), p.getUnit(),
                p.getCategory().getCatId(), p.getCategory().getName()
        );
    }
}
