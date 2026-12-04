package com.productmanagement.ms.catalog.dto;

import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** The category as it appears inside a product. */
@Getter
@Setter
@NoArgsConstructor
public class CategorySummaryResponse {

	private UUID id;

	private String name;

}
