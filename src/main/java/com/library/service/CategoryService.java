package com.library.service;

import com.library.dto.CategoryDTO;
import com.library.entity.Category;
import com.library.exception.BusinessException;
import com.library.exception.ResourceNotFoundException;
import com.library.mapper.CategoryMapper;
import com.library.repository.CategoryRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class CategoryService {

    @Inject
    CategoryRepository categoryRepository;

    @Inject
    CategoryMapper categoryMapper;

    public List<CategoryDTO> findAll() {
        return categoryRepository.listAll().stream()
                .map(categoryMapper::toDTO)
                .collect(Collectors.toList());
    }

    public CategoryDTO findById(Long id) {
        Category category = categoryRepository.findByIdOptional(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
        return categoryMapper.toDTO(category);
    }

    @Transactional
    public CategoryDTO create(CategoryDTO categoryDTO) {
        if (categoryRepository.findByCode(categoryDTO.getCode()).isPresent()) {
            throw new BusinessException("Category with code " + categoryDTO.getCode() + " already exists");
        }

        Category category = categoryMapper.toEntity(categoryDTO);
        categoryRepository.persist(category);
        return categoryMapper.toDTO(category);
    }

    @Transactional
    public CategoryDTO update(Long id, CategoryDTO categoryDTO) {
        Category category = categoryRepository.findByIdOptional(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
        categoryMapper.updateEntity(category, categoryDTO);
        return categoryMapper.toDTO(category);
    }

    @Transactional
    public void delete(Long id) {
        Category category = categoryRepository.findByIdOptional(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
        categoryRepository.delete(category);
    }
}
