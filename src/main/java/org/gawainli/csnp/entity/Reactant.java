// src/main/java/org/gawainli/csnp/entity/Reactant.java
package org.gawainli.csnp.entity;

import lombok.Data;

@Data
public class Reactant {
    private String name;
    private int count;

    public Reactant(String name, int count) {
        this.name = name;
        this.count = count;
    }
}
