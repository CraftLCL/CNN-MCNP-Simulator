package org.gawainli.demo.sample2;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

class Membrane {
    Map<String, Molecule> molecules;

    Membrane() {
        this.molecules = new HashMap<>();
    }

    void addMolecule(String name, int count) {
        molecules.put(name, new Molecule(name, count));
    }

    void applyRules(List<Rule> rules) {
        for (Rule rule : rules) {
            rule.apply(molecules);
        }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (Molecule molecule : molecules.values()) {
            sb.append(molecule.toString()).append(" ");
        }
        return sb.toString().trim();
    }
}
