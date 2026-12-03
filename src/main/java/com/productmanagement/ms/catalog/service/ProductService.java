package com.productmanagement.ms.catalog.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.productmanagement.ms.catalog.dto.ProductRequest;
import com.productmanagement.ms.catalog.dto.ProductResponse;
import com.productmanagement.ms.catalog.entity.Product;
import com.productmanagement.ms.catalog.exception.ProductNotFoundException;
import com.productmanagement.ms.catalog.mapper.ProductMapper;
import com.productmanagement.ms.catalog.repository.ProductRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductService {

	private final ProductRepository productRepository;

	private final ProductMapper productMapper;

	public ProductResponse create(ProductRequest request) {
		Product saved = productRepository.saveAndFlush(productMapper.toEntity(request));
		return productMapper.toResponse(saved);
	}

	@Transactional(readOnly = true)
	public ProductResponse get(UUID id) {
		return productMapper.toResponse(findProduct(id));
	}

	@Transactional(readOnly = true)
	public Page<ProductResponse> list(Pageable pageable) {
		return productRepository.findAll(pageable).map(productMapper::toResponse);
	}

	public ProductResponse update(UUID id, ProductRequest request) {
		Product product = findProduct(id);
		productMapper.updateEntity(request, product);
		return productMapper.toResponse(productRepository.saveAndFlush(product));
	}

	public void delete(UUID id) {
		productRepository.softDelete(findProduct(id));
	}

	private Product findProduct(UUID id) {
		return productRepository.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
	}

}
