// src/main/java/org/gawainli/csnp/entity/ProductItem.java
package org.gawainli.csnp.entity;

import lombok.Data;

@Data
public class ProductItem {
    private String name;
    private int count;

    public ProductItem(String name, int count) {
        this.name = name;
        this.count = count;
    }
}