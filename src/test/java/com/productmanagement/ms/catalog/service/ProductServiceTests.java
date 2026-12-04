package com.productmanagement.ms.catalog.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.productmanagement.ms.catalog.dto.ProductRequest;
import com.productmanagement.ms.catalog.entity.Product;
import com.productmanagement.ms.catalog.exception.InvalidCategoryException;
import com.productmanagement.ms.catalog.exception.ProductNotFoundException;
import com.productmanagement.ms.catalog.mapper.ProductMapper;
import com.productmanagement.ms.catalog.repository.CategoryRepository;
import com.productmanagement.ms.catalog.repository.ProductRepository;

@ExtendWith(MockitoExtension.class)
class ProductServiceTests {

	private static final UUID UNKNOWN_ID = UUID.randomUUID();

	@Mock
	private ProductRepository productRepository;

	@Mock
	private CategoryRepository categoryRepository;

	@Mock
	private ProductMapper productMapper;

	@InjectMocks
	private ProductService productService;

	@Test
	void getUnknownProductThrowsNotFound() {
		when(productRepository.findById(UNKNOWN_ID)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> productService.get(UNKNOWN_ID))
				.isInstanceOf(ProductNotFoundException.class)
				.hasMessage("Product " + UNKNOWN_ID + " not found");
	}

	@Test
	void updateUnknownProductThrowsNotFoundAndSavesNothing() {
		when(productRepository.findById(UNKNOWN_ID)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> productService.update(UNKNOWN_ID, request(UUID.randomUUID())))
				.isInstanceOf(ProductNotFoundException.class);
		verify(productRepository, never()).saveAndFlush(any());
	}

	@Test
	void deleteUnknownProductThrowsNotFoundAndDeletesNothing() {
		when(productRepository.findById(UNKNOWN_ID)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> productService.delete(UNKNOWN_ID))
				.isInstanceOf(ProductNotFoundException.class);
		verify(productRepository, never()).softDelete(any(Product.class));
	}

	@Test
	void createWithUnknownCategoryThrowsInvalidCategoryAndSavesNothing() {
		UUID categoryId = UUID.randomUUID();
		when(categoryRepository.findById(categoryId)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> productService.create(request(categoryId)))
				.isInstanceOf(InvalidCategoryException.class)
				.hasMessage("Category " + categoryId + " not found");
		verify(productRepository, never()).saveAndFlush(any());
	}

	private static ProductRequest request(UUID categoryId) {
		ProductRequest request = new ProductRequest();
		request.setName("Desk");
		request.setPrice(new BigDecimal("10.00"));
		request.setCategoryId(categoryId);
		return request;
	}

}
