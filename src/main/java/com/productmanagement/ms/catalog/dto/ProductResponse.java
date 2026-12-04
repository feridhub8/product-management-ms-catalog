package com.productmanagement.ms.catalog.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ProductResponse {

	private UUID id;

	private String name;

	private String description;

	private BigDecimal price;

	private CategorySummaryResponse category;

	private Instant createdAt;

	private Instant updatedAt;

}
