package com.mercury.model;

import lombok.*;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;

@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Item {
    private BigInteger id;
    private String name;
    private String sku;
    private String description;
    private Category category;
    private int availableQty;
    private Timestamp createdAt;
    private Timestamp modifiedAt;
    private BigDecimal unitPrice;
}
