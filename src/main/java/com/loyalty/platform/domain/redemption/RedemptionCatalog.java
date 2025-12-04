package com.loyalty.platform.domain.redemption;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "redemption_catalog")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RedemptionCatalog {

    @Id
    private String id;

    @Indexed(unique = true)
    private String catalogItemId;

    private String name;

    private String description;

    private String category;

    private Double pointsCost;

    private String imageUrl;

    private Boolean available;

    private Integer stockQuantity;
}
