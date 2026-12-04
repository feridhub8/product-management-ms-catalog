package com.productmanagement.ms.catalog.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.productmanagement.ms.catalog.dto.CategoryRequest;
import com.productmanagement.ms.catalog.entity.Category;
import com.productmanagement.ms.catalog.exception.CategoryInUseException;
import com.productmanagement.ms.catalog.exception.CategoryNameTakenException;
import com.productmanagement.ms.catalog.exception.CategoryNotFoundException;
import com.productmanagement.ms.catalog.mapper.CategoryMapper;
import com.productmanagement.ms.catalog.repository.CategoryRepository;
import com.productmanagement.ms.catalog.repository.ProductRepository;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTests {

	private static final UUID ID = UUID.randomUUID();

	@Mock
	private CategoryRepository categoryRepository;

	@Mock
	private ProductRepository productRepository;

	@Mock
	private CategoryMapper categoryMapper;

	@InjectMocks
	private CategoryService categoryService;

	@Test
	void getUnknownCategoryThrowsNotFound() {
		when(categoryRepository.findById(ID)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> categoryService.get(ID))
				.isInstanceOf(CategoryNotFoundException.class)
				.hasMessage("Category " + ID + " not found");
	}

	@Test
	void createWithTakenNameThrowsAndSavesNothing() {
		when(categoryRepository.existsByNameIgnoreCase("Phones")).thenReturn(true);

		assertThatThrownBy(() -> categoryService.create(request("Phones")))
				.isInstanceOf(CategoryNameTakenException.class);
		verify(categoryRepository, never()).saveAndFlush(any());
	}

	@Test
	void updateToTakenNameThrowsAndSavesNothing() {
		when(categoryRepository.findById(ID)).thenReturn(Optional.of(new Category()));
		when(categoryRepository.existsByNameIgnoreCaseAndIdNot("Phones", ID)).thenReturn(true);

		assertThatThrownBy(() -> categoryService.update(ID, request("Phones")))
				.isInstanceOf(CategoryNameTakenException.class);
		verify(categoryRepository, never()).saveAndFlush(any());
	}

	@Test
	void deleteUnknownCategoryThrowsNotFoundAndDeletesNothing() {
		when(categoryRepository.findById(ID)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> categoryService.delete(ID))
				.isInstanceOf(CategoryNotFoundException.class);
		verify(categoryRepository, never()).softDelete(any(Category.class));
	}

	@Test
	void deleteCategoryWithProductsThrowsInUseAndDeletesNothing() {
		when(categoryRepository.findById(ID)).thenReturn(Optional.of(new Category()));
		when(productRepository.existsByCategoryId(ID)).thenReturn(true);

		assertThatThrownBy(() -> categoryService.delete(ID))
				.isInstanceOf(CategoryInUseException.class);
		verify(categoryRepository, never()).softDelete(any(Category.class));
	}

	private static CategoryRequest request(String name) {
		CategoryRequest request = new CategoryRequest();
		request.setName(name);
		return request;
	}

}
