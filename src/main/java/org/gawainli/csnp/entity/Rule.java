package org.gawainli.csnp.entity;

import lombok.Data;

import java.util.List;

@Data
public class Rule {

    String name;

    String regx;

    List<Reactant> reactants;

    List<Product> products;


    public Rule(String name, String regx, List<Reactant> reactants, List<Product> products) {
        this.name = name;
        this.regx = regx;
        this.reactants = reactants;
        this.products = products;
    }


    boolean regxAssert(String moleculesString) {
        return moleculesString.matches(regx);
    }




}
