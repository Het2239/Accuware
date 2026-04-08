package com.example.Accuware.service;


import com.example.Accuware.dto.CategoryRequestDTO;
import com.example.Accuware.dto.CategoryResponseDTO;
import com.example.Accuware.entity.Category;
import com.example.Accuware.exception.BusinessException;
import com.example.Accuware.exception.ResourceNotFoundException;
import com.example.Accuware.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

// service/CategoryService.java
@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryResponseDTO addCategory(CategoryRequestDTO dto) {
        if (categoryRepository.findByName(dto.getName()).isPresent()) {
            throw new BusinessException("Category already exists: " + dto.getName());
        }
        Category category = new Category();
        category.setName(dto.getName());
        Category saved = categoryRepository.save(category);
        return toResponse(saved);
    }

    public CategoryResponseDTO updateCategory(Integer catId, CategoryRequestDTO dto) {
        Category category = categoryRepository.findById(catId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + catId));
        category.setName(dto.getName());
        return toResponse(categoryRepository.save(category));
    }

    public void deleteCategory(Integer catId) {
        if (!categoryRepository.existsById(catId)) {
            throw new ResourceNotFoundException("Category not found: " + catId);
        }
        categoryRepository.deleteById(catId);
    }

    public CategoryResponseDTO getById(Integer catId) {
        return categoryRepository.findById(catId)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + catId));
    }

    public List<CategoryResponseDTO> search(String name) {
        return categoryRepository.findByNameContainingIgnoreCase(name)
                .stream().map(this::toResponse).toList();
    }

    public List<CategoryResponseDTO> getAll() {
        return categoryRepository.findAll()
                .stream().map(this::toResponse).toList();
    }

    private CategoryResponseDTO toResponse(Category c) {
        return new CategoryResponseDTO(c.getCatId(), c.getName());
    }
}