package com.productmanagement.ms.catalog.dto;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ProductRequest {

	@NotBlank
	@Size(max = 200)
	private String name;

	private String description;

	@NotNull
	@Positive
	@Digits(integer = 10, fraction = 2)
	private BigDecimal price;

	@NotNull
	private UUID categoryId;

}
