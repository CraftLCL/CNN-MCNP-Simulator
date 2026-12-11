package org.gawainli.csnp.config;

import lombok.Data;

import javax.xml.bind.annotation.*;

@Data
@XmlRootElement(name = "reactantConfig")
@XmlAccessorType(XmlAccessType.FIELD)
public class ReactantConfig {
    private String name;
    private int count;
}