package org.gawainli.demo.sample1;

import java.util.Map;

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

    void apply(Map<String, Molecule> membrane, Map<String, Integer> changes) {
        if (canApply(membrane)) {
            // 消耗反应物
            for (Map.Entry<String, Integer> entry : reactants.entrySet()) {
                membrane.get(entry.getKey()).count -= entry.getValue();
            }
            // 产生产物
            for (Map.Entry<String, Integer> entry : products.entrySet()) {
                changes.put(entry.getKey(), changes.getOrDefault(entry.getKey(), 0) + entry.getValue());
            }
        }
    }
}
