package org.gawainli.demo.sample1;

import java.util.Map;
import java.util.HashMap;
import java.util.List;

class Membrane {
    Map<String, Molecule> molecules;

    Membrane() {
        this.molecules = new HashMap<>();
    }

    void addMolecule(String name, int count) {
        molecules.put(name, new Molecule(name, count));
    }

    // 应用规则，并返回是否至少有一个规则被应用
    boolean applyRules(List<Rule> rules) {
        boolean appliedAtLeastOneRule = false;
        Map<String, Integer> changes = new HashMap<>();

        for (Rule rule : rules) {
            while (rule.canApply(molecules)) {
                appliedAtLeastOneRule = true;
                rule.apply(molecules, changes);
            }
        }

        // 更新膜中的对象状态
        for (Map.Entry<String, Integer> entry : changes.entrySet()) {
            molecules.putIfAbsent(entry.getKey(), new Molecule(entry.getKey(), 0));
            molecules.get(entry.getKey()).count += entry.getValue();
        }

        return appliedAtLeastOneRule;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (Molecule molecule : molecules.values()) {
            if (molecule.count > 0) {
                sb.append(molecule.toString()).append(" ");
            }
        }
        return sb.toString().trim();
    }
}
