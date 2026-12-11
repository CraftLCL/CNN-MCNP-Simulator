package org.gawainli.csnp.config;

import lombok.Data;

import javax.xml.bind.annotation.*;
import java.util.List;
import java.util.Map;

@Data
@XmlRootElement(name = "productConfig")
@XmlAccessorType(XmlAccessType.FIELD)
public class ProductConfig {
    private String targetName;
    @XmlElementWrapper(name = "products")
    @XmlElement(name = "product")
    private List<ProductItemConfig> productItemConfig;
}