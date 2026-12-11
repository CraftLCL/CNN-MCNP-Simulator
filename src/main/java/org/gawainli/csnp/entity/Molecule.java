package org.gawainli.csnp.entity;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
public class Molecule {
    String name;
    int count;

    public Molecule(String name, int count) {
        this.name = name;
        this.count = count;
    }

    @Override
    public String toString() {
        return name + "^" + count;
    }
}