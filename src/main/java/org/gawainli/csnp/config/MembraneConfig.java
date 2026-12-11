package org.gawainli.csnp.config;

import lombok.Data;

import javax.xml.bind.annotation.*;
import java.lang.ref.WeakReference;
import java.util.List;
import java.util.Map;

@Data
@XmlRootElement(name = "membraneConfig")
@XmlAccessorType(XmlAccessType.FIELD)
public class MembraneConfig {
    private String name;
    @XmlElementWrapper(name = "molecules")
    @XmlElement(name = "molecule")
    private List<MoleculeConfig> molecules;
    @XmlElementWrapper(name = "rules")
    @XmlElement(name = "rule")
    private List<RuleConfig> rules;
    @XmlElementWrapper(name = "membraneMap")
    @XmlElement(name = "membrane")
    private List<MembraneConfig> membraneMap;

    // 父级膜的名称
    @XmlTransient
    private String parentName;

}