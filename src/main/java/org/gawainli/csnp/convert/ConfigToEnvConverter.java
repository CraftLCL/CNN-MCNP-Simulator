package org.gawainli.csnp.convert;

import org.gawainli.csnp.config.*;
import org.gawainli.csnp.entity.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ConfigToEnvConverter {
    public static Env convert(Config config) throws IOException {
        Env env = new Env();

        // 解析膜
        for (MembraneConfig membraneConfig : config.getMembranes()) {
            Membrane membrane = createMembrane(membraneConfig, env);
            env.addMembrane(membrane.getName(), membrane);
        }

        // 解析传输
        for (TransmissionConfig transmissionConfig : config.getTransmissions()) {
            Transmission transmission = new Transmission(
                    transmissionConfig.getSourceMembrane(),
                    transmissionConfig.getTargetMembrane(),
                    transmissionConfig.toMoleculeList()
            );
            env.addTransmission(transmission);
        }
        // 解析分子输入
        for (MoleculeInputConfig moleculeInputConfig : config.getMoleculeInputs()) {
            MoleculeInput moleculeInput = createMoleculeInput(moleculeInputConfig, env);
            env.addMoleculeInput(moleculeInput);
        }

        return env;
    }

    private static Membrane createMembrane(MembraneConfig membraneConfig, Env env) {
        Map<String, Membrane> nestedMembranes = new HashMap<>();
        for (MembraneConfig nestedMembraneConfig : membraneConfig.getMembraneMap()) {
            nestedMembraneConfig.setParentName(membraneConfig.getName()); // 设置父级膜
            Membrane nestedMembrane = createMembrane(nestedMembraneConfig, env);
            nestedMembranes.put(nestedMembraneConfig.getName(), nestedMembrane);
            env.addMembrane(nestedMembrane.getName(), nestedMembrane); // 将子膜添加到env中
        }

        List<Rule> rules = new ArrayList<>();
        for (RuleConfig ruleConfig : membraneConfig.getRules()) {
            List<Product> products = new ArrayList<>();
            for (ProductConfig productConfig : ruleConfig.getProducts()) {
                List<ProductItem> productItems = productConfig.getProductItemConfig().stream()
                        .map(item -> new ProductItem(item.getName(), item.getCount()))
                        .collect(Collectors.toList());
                products.add(new Product(productConfig.getTargetName(), productItems));
            }
            rules.add(new Rule(ruleConfig.getName(), ruleConfig.getRegx(), ruleConfig.getReactants().stream().map(reactantConfig -> new Reactant(reactantConfig.getName(), reactantConfig.getCount())).collect(Collectors.toList()), products));
        }

        Membrane membrane = new Membrane(membraneConfig.getName(), nestedMembranes, env, rules);
        for (MoleculeConfig moleculeConfig : membraneConfig.getMolecules()) {
            membrane.addMolecule(moleculeConfig.getName(), moleculeConfig.getCount());
        }

        membrane.setParentName(membraneConfig.getParentName()); // 设置父级膜的名称

        return membrane;
    }
    private static MoleculeInput createMoleculeInput(MoleculeInputConfig moleculeInputConfig, Env env) {
        List<Molecule> molecules = moleculeInputConfig.getMolecules().stream()
                .map(config -> new Molecule(config.getName(), config.getCount()))
                .collect(Collectors.toList());
        return new MoleculeInput( molecules,moleculeInputConfig.getTargetMembraneName());
    }
}