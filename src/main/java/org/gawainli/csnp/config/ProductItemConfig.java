package org.gawainli.csnp.config;

import lombok.Data;

import javax.xml.bind.annotation.*;

@Data
@XmlAccessorType(XmlAccessType.FIELD)
public class ProductItemConfig {
    private String name;
    private int count;
}