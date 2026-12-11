package org.gawainli.csnp.convert;

import org.gawainli.csnp.config.Config;
import org.w3c.dom.Document;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Unmarshaller;
import java.io.File;

public class XmlToEntityConverter {

    public static Config convert(File xmlFile) throws JAXBException {
        JAXBContext jaxbContext = JAXBContext.newInstance(Config.class);
        Unmarshaller unmarshaller = jaxbContext.createUnmarshaller();
        return (Config) unmarshaller.unmarshal(xmlFile);
    }

    public static Config convertXML(Document doc) throws JAXBException {
        JAXBContext jaxbContext = JAXBContext.newInstance(Config.class);
        Unmarshaller unmarshaller = jaxbContext.createUnmarshaller();
        return (Config) unmarshaller.unmarshal(doc);
    }
}