package org.gawainli.csnp.entity;

import lombok.Data;

import java.util.List;

@Data
public class Transmission {
    String sourceMembrane;
    String targetMembrane;
    //能够传递的分子
    List<Molecule> molecules;

    public Transmission(String sourceCell, String targetCell, List<Molecule> molecules) {
        this.sourceMembrane = sourceCell;
        this.targetMembrane = targetCell;
        this.molecules = molecules;
    }

    @Override
    public String toString() {
        return "Transmission from " + sourceMembrane + " to " + targetMembrane + " with molecules: " + molecules;
    }
}
