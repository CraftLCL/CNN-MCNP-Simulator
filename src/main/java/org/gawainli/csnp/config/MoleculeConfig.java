package org.gawainli.csnp.config;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import javax.xml.bind.annotation.*;

@Data
@XmlRootElement(name = "molecule")
@XmlAccessorType(XmlAccessType.FIELD)
public class MoleculeConfig {
    private String name;
    private int count;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }
}