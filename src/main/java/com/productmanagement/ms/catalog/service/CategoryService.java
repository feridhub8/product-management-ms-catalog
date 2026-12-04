package com.productmanagement.ms.catalog.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.productmanagement.ms.catalog.dto.CategoryRequest;
import com.productmanagement.ms.catalog.dto.CategoryResponse;
import com.productmanagement.ms.catalog.entity.Category;
import com.productmanagement.ms.catalog.exception.CategoryInUseException;
import com.productmanagement.ms.catalog.exception.CategoryNameTakenException;
import com.productmanagement.ms.catalog.exception.CategoryNotFoundException;
import com.productmanagement.ms.catalog.mapper.CategoryMapper;
import com.productmanagement.ms.catalog.repository.CategoryRepository;
import com.productmanagement.ms.catalog.repository.ProductRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class CategoryService {

	private final CategoryRepository categoryRepository;

	private final ProductRepository productRepository;

	private final CategoryMapper categoryMapper;

	public CategoryResponse create(CategoryRequest request) {
		if (categoryRepository.existsByNameIgnoreCase(request.getName())) {
			throw new CategoryNameTakenException(request.getName());
		}
		Category saved = categoryRepository.saveAndFlush(categoryMapper.toEntity(request));
		return categoryMapper.toResponse(saved);
	}

	@Transactional(readOnly = true)
	public CategoryResponse get(UUID id) {
		return categoryMapper.toResponse(findCategory(id));
	}

	@Transactional(readOnly = true)
	public Page<CategoryResponse> list(Pageable pageable) {
		return categoryRepository.findAll(pageable).map(categoryMapper::toResponse);
	}

	public CategoryResponse update(UUID id, CategoryRequest request) {
		Category category = findCategory(id);
		if (categoryRepository.existsByNameIgnoreCaseAndIdNot(request.getName(), id)) {
			throw new CategoryNameTakenException(request.getName());
		}
		categoryMapper.updateEntity(request, category);
		return categoryMapper.toResponse(categoryRepository.saveAndFlush(category));
	}

	public void delete(UUID id) {
		Category category = findCategory(id);
		if (productRepository.existsByCategoryId(id)) {
			throw new CategoryInUseException(id);
		}
		categoryRepository.softDelete(category);
	}

	private Category findCategory(UUID id) {
		return categoryRepository.findById(id).orElseThrow(() -> new CategoryNotFoundException(id));
	}

}
