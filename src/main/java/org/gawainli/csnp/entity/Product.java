package org.gawainli.csnp.entity;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class Product {
    /**
     * 可以是某个膜的名字，也可以是out
     */
    String targetName;
    List<ProductItem> products;

    public Product(String targetName, List<ProductItem> products) {
        this.targetName = targetName;
        this.products = products;
    }

}
