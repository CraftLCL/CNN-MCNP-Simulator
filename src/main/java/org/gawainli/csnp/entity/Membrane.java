package org.gawainli.csnp.entity;


import lombok.Data;

import java.lang.ref.WeakReference;
import java.util.*;

@Data
public class Membrane {

    //膜的名字
    String name;

    //膜里面可以包含膜
    Map<String, Membrane> membraneMap;

    //父级膜的引用 使用父级膜的名称避免循环引用
    String parentName;


    //膜里面包含的分子
    Map<String, Molecule> molecules;

    // 定义一个rule的集合来存储当前膜中包含的所有规则
    List<Rule> rules;

    // 在Membrane类中添加一个属性存储output信息
    private StringBuilder currentOutput = new StringBuilder();

    Map<Rule, Integer> appliedRules = new HashMap<>();


    // Reference to the environment
    Env env;

    public Membrane(String name, Map<String, Membrane> membraneMap, Env env, List<Rule> rules) {
        this.name = name;
        this.env = env;
        this.membraneMap = membraneMap;
        this.molecules = new LinkedHashMap<>();
        this.rules = rules;

    }

    public Membrane(String name, Map<String, Membrane> membraneMap, Env env, List<Rule> rules, Map<String, Molecule> molecules) {
        this.name = name;
        this.env = env;
        this.membraneMap = membraneMap;
        this.molecules = molecules;
        this.rules = rules;
    }

    public void addMolecule(String name, int count) {
        //这里需要处理两种情况如果原来没有这个名字的分子，那么直接添加，如果有这个名字的分子，那么将数量加上count。
        if (molecules.containsKey(name)) {
            molecules.get(name).count += count;
        } else {
            molecules.put(name, new Molecule(name, count));
        }

    }

    boolean applyRules() {
        boolean appliedAtLeastOneRule = false;
        String applyRuleName = "";
        int applyRuleCount = 0;
        boolean printed = false;

        for (Rule rule : this.rules) {
            if (!printed && rule.regxAssert(moleculesString())) {
                System.out.println("Start Membrane:" + name + "  Current state: " + moleculesString() + "  regx:" + rule.regx);
                printed = true;
            }
            if (name.equals("aux9")){
                int i=1;
            }
            while (rule.regxAssert(moleculesString())) {
                consumeReactants(rule.reactants);
                applyRuleName = rule.name;
                applyRuleCount++;
                appliedAtLeastOneRule = true;
            }
            if (appliedAtLeastOneRule) {
                appliedRules.put(rule, applyRuleCount);
                System.out.println("Rule " + applyRuleName + " applied " + applyRuleCount + " times");
                break;
            }
        }

        return appliedAtLeastOneRule;
    }

    void generateProducts() throws Exception {
        for (Map.Entry<Rule, Integer> entry : appliedRules.entrySet()) {


            Rule rule = entry.getKey();
            int count = entry.getValue();
            for (Product product : rule.products) {
                if (product.getTargetName().isEmpty()){
                    throw new Exception("productName为null");
                }
                for (int i = 0; i < count; i++) {
                    if(product.getTargetName().equals("output")){
                        handleOutPutProduct(product);
                    }
                    else if (product.getTargetName().equals("out")) {
                        handleOutProduct(product);
                    } else if (product.getTargetName().equals("here")) {
                        handleHereProduct(product);
                    } else if (!product.getTargetName().equals("lambda")) {
                        handleInternalProduct(product,name);
                    }
                }
            }
        }

        appliedRules.clear(); // 清空已应用规则列表，为下一步做准备
    }

    String moleculesString() {
        StringBuilder stringBuilder = new StringBuilder();
        for (Map.Entry<String, Molecule> entry : molecules.entrySet()) {
            Molecule molecule = entry.getValue();
            stringBuilder.append(String.valueOf(molecule.name).repeat(Math.max(0, molecule.count)));
        }
        return stringBuilder.toString();
    }


    private void handleOutProduct(Product product) {
        Membrane parentMembrane = parentName != null ? env.getMembranes().get(parentName) : null;
        if (parentMembrane != null) {
            // 当前膜有父膜，将产品转移到父膜
            for (ProductItem item : product.getProducts()) {
                parentMembrane.addMolecule(item.getName(), item.getCount());
            }
        } else {
            // 当前膜是最外层膜，遍历传输列表
            boolean foundTransmission = false;
            for (Transmission transmission : env.getTransmissions()) {
                if (transmission.sourceMembrane.equals(name)) {
                    foundTransmission = true;
                    for (ProductItem item : product.getProducts()) {
                        if (transmission.molecules.stream().map(i -> i.name).toList().contains(item.getName())) {
                            Membrane targetMembrane = env.getMembranes().get(transmission.targetMembrane);
                            if (targetMembrane!=null){
                                targetMembrane.addMolecule(item.getName(), item.getCount());
                            }
                            else {
                                System.out.println("Can't find target:"+ transmission);
                            }

                        }
                    }
                }
            }

        }
    }

    private void handleOutPutProduct(Product product){
        outPut(product);
    }

    /***
     * 会把in替代为对应的膜的名字
     * @param product
     * @param name
     */
    private void handleInternalProduct(Product product,String name) {
        Membrane targetMembrane = membraneMap.get(product.getTargetName().replace("in", name));
        if(targetMembrane==null)
        {
            int a=1;
        }
        for (ProductItem item : product.getProducts()) {
            targetMembrane.addMolecule(item.getName(), item.getCount());
        }
    }

    private void handleHereProduct(Product product) {
        for (ProductItem item : product.getProducts()) {
            addMolecule(item.getName(), item.getCount());
        }
    }

    private void consumeReactants(List<Reactant> reactants) {
        for (Reactant reactant : reactants) {
            molecules.get(reactant.getName()).count -= reactant.getCount();
        }
    }

    private void outPut(Product product){
        for (ProductItem item : product.getProducts()) {
            String outputInfo = item.getName() + "^" + item.getCount();
            System.out.println("Output: " + outputInfo);
            // 收集输出信息
            if (!currentOutput.isEmpty()) {
                currentOutput.append(", ");
            }
            currentOutput.append(outputInfo);
        }
    }
    public void printStatus(){

        StringBuilder m= new StringBuilder("Molecule: ");
        for (Map.Entry<String, Molecule> entry : molecules.entrySet()) {
            Molecule molecule = entry.getValue();
//            System.out.println( molecule.getName() + ", Count: " + molecule.getCount());
            m.append(" ").append(molecule.getName()).append(" Count: ").append(molecule.getCount()).append(",");
        }
        System.out.println("END Membrane:" + name + "  Current state: " + moleculesString()+m+" ");
    }
    // 添加获取和重置output信息的方法
    public String getAndClearOutputInfo() {
        String result = currentOutput.toString();
        currentOutput = new StringBuilder();
        return result;
    }
}


