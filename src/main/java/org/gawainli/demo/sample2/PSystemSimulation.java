package org.gawainli.demo.sample2;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PSystemSimulation {
    public static void main(String[] args) {
        // 初始化膜
        Membrane membrane = new Membrane();
        membrane.addMolecule("a", 2);
        membrane.addMolecule("c", 2);

        // 定义规则
        List<Rule> rules = new ArrayList<>();

        // 规则1: a -> b
        Map<String, Integer> reactants1 = new HashMap<>();
        reactants1.put("a", 1);
        Map<String, Integer> products1 = new HashMap<>();
        products1.put("b", 1);
        rules.add(new Rule(reactants1, products1));

        // 规则2: bc -> d2
        Map<String, Integer> reactants2 = new HashMap<>();
        reactants2.put("b", 1);
        reactants2.put("c", 1);
        Map<String, Integer> products2 = new HashMap<>();
        products2.put("d", 2);
        rules.add(new Rule(reactants2, products2));

        // 执行模拟
        System.out.println("Initial state: " + membrane);

        for (int step = 1; step <= 2; step++) { // 假设运行2个时间拍
            membrane.applyRules(rules);
            System.out.println("Step " + step + ": " + membrane);
        }
    }
}