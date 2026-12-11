package org.gawainli.csnp.config;

import lombok.Data;
import org.gawainli.csnp.entity.Molecule;

import javax.xml.bind.annotation.*;
import java.util.List;
import java.util.Map;

@Data
@XmlRootElement(name = "transmissionConfig")
@XmlAccessorType(XmlAccessType.FIELD)
public class TransmissionConfig {
    private String sourceMembrane;
    private String targetMembrane;
    @XmlElementWrapper(name = "molecules")
    @XmlElement(name = "molecule")
    private List<MoleculeConfig> molecules;

    //把MoleculeConfig转化为Molecule
    public List<Molecule> toMoleculeList() {
        return molecules.stream()
                .map(moleculeConfig -> new Molecule(moleculeConfig.getName(), moleculeConfig.getCount()))
                .toList();
    }
}
