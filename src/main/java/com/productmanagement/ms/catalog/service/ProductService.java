package com.productmanagement.ms.catalog.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.productmanagement.ms.catalog.dto.ProductRequest;
import com.productmanagement.ms.catalog.dto.ProductResponse;
import com.productmanagement.ms.catalog.entity.Category;
import com.productmanagement.ms.catalog.entity.Product;
import com.productmanagement.ms.catalog.exception.InvalidCategoryException;
import com.productmanagement.ms.catalog.exception.ProductNotFoundException;
import com.productmanagement.ms.catalog.mapper.ProductMapper;
import com.productmanagement.ms.catalog.repository.CategoryRepository;
import com.productmanagement.ms.catalog.repository.ProductRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductService {

	private final ProductRepository productRepository;

	private final CategoryRepository categoryRepository;

	private final ProductMapper productMapper;

	public ProductResponse create(ProductRequest request) {
		Product product = productMapper.toEntity(request);
		product.setCategory(findCategory(request.getCategoryId()));
		return productMapper.toResponse(productRepository.saveAndFlush(product));
	}

	@Transactional(readOnly = true)
	public ProductResponse get(UUID id) {
		return productMapper.toResponse(findProduct(id));
	}

	/** Lists all active products, or only those of {@code categoryId} when it is given. */
	@Transactional(readOnly = true)
	public Page<ProductResponse> list(UUID categoryId, Pageable pageable) {
		Page<Product> products = categoryId == null
				? productRepository.findAll(pageable)
				: productRepository.findByCategoryId(categoryId, pageable);
		return products.map(productMapper::toResponse);
	}

	public ProductResponse update(UUID id, ProductRequest request) {
		Product product = findProduct(id);
		Category category = findCategory(request.getCategoryId());
		productMapper.updateEntity(request, product);
		product.setCategory(category);
		return productMapper.toResponse(productRepository.saveAndFlush(product));
	}

	public void delete(UUID id) {
		productRepository.softDelete(findProduct(id));
	}

	private Product findProduct(UUID id) {
		return productRepository.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
	}

	private Category findCategory(UUID categoryId) {
		return categoryRepository.findById(categoryId).orElseThrow(() -> new InvalidCategoryException(categoryId));
	}

}
