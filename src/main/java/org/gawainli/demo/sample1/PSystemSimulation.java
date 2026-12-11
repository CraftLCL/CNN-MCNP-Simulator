package org.gawainli.demo.sample1;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import java.util.*;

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

        int step = 0;
        boolean rulesApplied;

        // 不断运行时间拍，直到没有规则可以应用
        do {
            step++;
            rulesApplied = membrane.applyRules(rules);  // 检查是否有规则被应用
            if(rulesApplied){
                System.out.println("Step " + step + ": " + membrane);
            }
        } while (rulesApplied);  // 如果至少一个规则被应用，继续执行

        System.out.println("No more rules can be applied. Simulation ends.");
        System.out.println("Simulation finished after " + step + " steps.");
    }
}
