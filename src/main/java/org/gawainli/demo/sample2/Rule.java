package org.gawainli.demo.sample2;

import java.util.Map;

class Rule {
    Map<String, Integer> reactants;
    Map<String, Integer> products;

    Rule(Map<String, Integer> reactants, Map<String, Integer> products) {
        this.reactants = reactants;
        this.products = products;
    }

    boolean canApply(Map<String, Molecule> membrane) {
        for (Map.Entry<String, Integer> entry : reactants.entrySet()) {
            if (!membrane.containsKey(entry.getKey()) || membrane.get(entry.getKey()).count < entry.getValue()) {
                return false;
            }
        }
        return true;
    }

    void apply(Map<String, Molecule> membrane) {
        if (canApply(membrane)) {
            for (Map.Entry<String, Integer> entry : reactants.entrySet()) {
                membrane.get(entry.getKey()).count -= entry.getValue();
            }
            for (Map.Entry<String, Integer> entry : products.entrySet()) {
                membrane.putIfAbsent(entry.getKey(), new Molecule(entry.getKey(), 0));
                membrane.get(entry.getKey()).count += entry.getValue();
            }
        }
    }
}