package org.gawainli.csnp.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.gawainli.csnp.entity.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * JSON格式的仿真数据记录器，用于Web可视化
 */
public class JsonReporter {

    private final List<Map<String, Object>> steps = new ArrayList<>();
    private final List<String> selectedMembranes;
    private final List<String> allMembraneNames;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public JsonReporter(List<String> allMembraneNames, String membraneSelectionStr) {
        this.allMembraneNames = new ArrayList<>(allMembraneNames);
        if (membraneSelectionStr != null && !membraneSelectionStr.trim().isEmpty()) {
            selectedMembranes = Arrays.stream(membraneSelectionStr.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toList());
        } else {
            selectedMembranes = new ArrayList<>(allMembraneNames);
        }
    }

    /**
     * 记录一个仿真步骤
     */
    public void recordStep(int step, Map<String, Membrane> membranes, String outputInfo) {
        Map<String, Object> stepData = new LinkedHashMap<>();
        stepData.put("step", step);

        Map<String, Object> membraneStates = new LinkedHashMap<>();
        for (String membraneName : selectedMembranes) {
            Membrane membrane = membranes.get(membraneName);
            if (membrane != null) {
                Map<String, Object> membraneState = new LinkedHashMap<>();
                Map<String, Integer> molecules = new LinkedHashMap<>();
                membrane.getMolecules().forEach((name, molecule) -> {
                    if (molecule.getCount() > 0) {
                        molecules.put(name, molecule.getCount());
                    }
                });
                membraneState.put("molecules", molecules);
                membraneState.put("moleculeString", formatMolecules(membrane.getMolecules()));
                membraneStates.put(membraneName, membraneState);
            }
        }
        stepData.put("membranes", membraneStates);
        stepData.put("output", outputInfo != null ? outputInfo : "");
        steps.add(stepData);
    }

    /**
     * 获取系统结构信息(膜层次、传输、规则)
     */
    public static Map<String, Object> getSystemStructure(Env env) {
        Map<String, Object> structure = new LinkedHashMap<>();

        // 膜信息
        List<Map<String, Object>> membraneList = new ArrayList<>();
        for (Map.Entry<String, Membrane> entry : env.getMembranes().entrySet()) {
            Membrane m = entry.getValue();
            Map<String, Object> memInfo = new LinkedHashMap<>();
            memInfo.put("name", m.getName());
            memInfo.put("parentName", m.getParentName());

            // 子膜
            List<String> children = new ArrayList<>(m.getMembraneMap().keySet());
            memInfo.put("children", children);

            // 分子
            Map<String, Integer> molecules = new LinkedHashMap<>();
            m.getMolecules().forEach((name, mol) -> {
                if (mol.getCount() > 0) {
                    molecules.put(name, mol.getCount());
                }
            });
            memInfo.put("molecules", molecules);

            // 规则
            List<Map<String, Object>> rules = new ArrayList<>();
            for (Rule rule : m.getRules()) {
                Map<String, Object> ruleInfo = new LinkedHashMap<>();
                ruleInfo.put("name", rule.getName());
                ruleInfo.put("regx", rule.getRegx());

                List<String> reactants = rule.getReactants().stream()
                        .map(r -> r.getName() + "^" + r.getCount())
                        .collect(Collectors.toList());
                ruleInfo.put("reactants", reactants);

                List<Map<String, Object>> products = new ArrayList<>();
                for (Product p : rule.getProducts()) {
                    Map<String, Object> prodInfo = new LinkedHashMap<>();
                    prodInfo.put("target", p.getTargetName());
                    List<String> items = p.getProducts().stream()
                            .map(item -> item.getName() + "^" + item.getCount())
                            .collect(Collectors.toList());
                    prodInfo.put("items", items);
                    products.add(prodInfo);
                }
                ruleInfo.put("products", products);
                rules.add(ruleInfo);
            }
            memInfo.put("rules", rules);
            membraneList.add(memInfo);
        }
        structure.put("membranes", membraneList);

        // 传输信息
        List<Map<String, Object>> transmissions = new ArrayList<>();
        for (Transmission t : env.getTransmissions()) {
            Map<String, Object> tInfo = new LinkedHashMap<>();
            tInfo.put("source", t.getSourceMembrane());
            tInfo.put("target", t.getTargetMembrane());
            List<String> mols = t.getMolecules().stream()
                    .map(mol -> mol.getName())
                    .collect(Collectors.toList());
            tInfo.put("molecules", mols);
            transmissions.add(tInfo);
        }
        structure.put("transmissions", transmissions);

        return structure;
    }

    /**
     * 获取完整仿真数据JSON
     */
    public String toJson() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalSteps", steps.size());
        result.put("selectedMembranes", selectedMembranes);
        result.put("allMembranes", allMembraneNames);
        result.put("steps", steps);
        return gson.toJson(result);
    }

    /**
     * 获取仿真摘要数据
     */
    public Map<String, Object> getSummary() {
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("totalSteps", steps.size());
        summary.put("totalMembranes", allMembraneNames.size());
        summary.put("selectedMembranes", selectedMembranes);

        // 最终状态
        if (!steps.isEmpty()) {
            summary.put("finalState", steps.get(steps.size() - 1));
        }

        // 收集所有输出
        List<String> outputs = steps.stream()
                .map(s -> (String) s.get("output"))
                .filter(s -> s != null && !s.isEmpty())
                .collect(Collectors.toList());
        summary.put("outputs", outputs);

        return summary;
    }

    public List<Map<String, Object>> getSteps() {
        return steps;
    }

    private String formatMolecules(Map<String, Molecule> molecules) {
        return molecules.values().stream()
                .filter(m -> m.getCount() > 0)
                .map(m -> m.getName() + "^" + m.getCount())
                .collect(Collectors.joining(" "));
    }
}

