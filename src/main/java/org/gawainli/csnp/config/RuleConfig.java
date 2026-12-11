package org.gawainli.csnp.config;

import lombok.Data;
import org.gawainli.csnp.entity.Reactant;

import javax.xml.bind.annotation.*;
import java.util.List;
import java.util.Map;

@Data
@XmlRootElement(name = "ruleConfig")
@XmlAccessorType(XmlAccessType.FIELD)
public class RuleConfig {
    private String name;
    private String regx;
    @XmlElementWrapper(name = "reactants")
    @XmlElement(name = "reactant")
    private List<ReactantConfig> reactants;
    @XmlElementWrapper(name = "products")
    @XmlElement(name = "productConfig")
    private List<ProductConfig> products;
}