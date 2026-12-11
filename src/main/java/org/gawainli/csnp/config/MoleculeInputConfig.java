package org.gawainli.csnp.config;

import lombok.Data;

import javax.xml.bind.annotation.*;
import java.util.List;

@Data
@XmlAccessorType(XmlAccessType.FIELD)
public class MoleculeInputConfig {
    @XmlElement(name = "targetMembraneName")
    private String targetMembraneName;

    @XmlElementWrapper(name = "molecules")
    @XmlElement(name = "molecule")
    private List<MoleculeConfig> molecules;

}