package org.gawainli.csnp.config;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import javax.xml.bind.annotation.*;
import java.util.List;

@Data
@XmlRootElement(name = "config")
@XmlAccessorType(XmlAccessType.FIELD)
public class Config {
    @XmlElementWrapper(name = "membranes")
    @XmlElement(name = "membrane")
    private List<MembraneConfig> membranes;
    @XmlElementWrapper(name = "transmissions")
    @XmlElement(name = "transmission")
    private List<TransmissionConfig> transmissions;
    @XmlElementWrapper(name = "moleculeInputs")
    @XmlElement(name = "moleculeInput")
    private List<MoleculeInputConfig> moleculeInputs;
}