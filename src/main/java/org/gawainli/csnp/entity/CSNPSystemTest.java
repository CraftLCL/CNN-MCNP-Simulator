package org.gawainli.csnp.entity;

import org.gawainli.csnp.config.Config;
import org.gawainli.csnp.convert.ConfigToEnvConverter;
import org.gawainli.csnp.convert.XmlToEntityConverter;
import org.w3c.dom.Document;
import org.xml.sax.InputSource;
import org.xml.sax.XMLReader;

import javax.xml.XMLConstants;
import javax.xml.bind.JAXBException;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;
import java.io.File;
import java.io.FileInputStream;
import java.util.*;

public class CSNPSystemTest {
    public static void main(String[] args) {

        addCSNPNew();

    }

    public static void firstTest() throws Exception {
        Env env = new Env();

        //新建规则集合
        List<Rule> aux1_rules = new ArrayList<>();
        List<Rule> aux11_rules = new ArrayList<>();
//新建规则r1 ab->(ab,aux1_1)
        List<Reactant> reactants = new ArrayList<>();
        reactants.add(new Reactant("a", 1));
        reactants.add(new Reactant("b", 1));
        List<Product> productList = new ArrayList<>();
        List<ProductItem> productItems = new ArrayList<>();
        productItems.add(new ProductItem("a", 1));
        productItems.add(new ProductItem("b", 1));
        productList.add(new Product("aux1_1", productItems));
        aux1_rules.add(new Rule("r1", "-a+b+c+d+", reactants, productList));

//新建规则r3 a->(a,out)
        List<Reactant> reactants3 = new ArrayList<>();
        reactants3.add(new Reactant("a", 1));
        List<Product> productList3 = new ArrayList<>();
        List<ProductItem> productItems3 = new ArrayList<>();
        productItems3.add(new ProductItem("a", 1));
        productList3.add(new Product("out", productItems3));
        aux1_rules.add(new Rule("r3", "-a+c+d+", reactants3, productList3));

//新建规则r2 ab->lambda
        List<Reactant> reactants2 = new ArrayList<>();
        reactants2.add(new Reactant("a", 1));
        reactants2.add(new Reactant("b", 1));
        List<Product> productList2 = new ArrayList<>();
        List<ProductItem> productItems2 = new ArrayList<>();
        productList2.add(new Product("lambda", productItems2));
        aux11_rules.add(new Rule("r2", "a+b+", reactants2, productList2));

//新建膜aux1_1
        Membrane aux1_1 = new Membrane("aux1_1", new HashMap<>(), env, aux11_rules);
        Map<String, Membrane> membraneMap = new LinkedHashMap<>();
        membraneMap.put("aux1_1", aux1_1);

//新建膜aux1
        Membrane aux1 = new Membrane("aux1", membraneMap, env, aux1_rules);
        aux1.addMolecule("-", 1);
        aux1.addMolecule("a", 4);
        aux1.addMolecule("b", 2);
        aux1.addMolecule("c", 1);
        aux1.addMolecule("d", 1);

//新建膜aux2
        Membrane aux2 = new Membrane("aux2", new HashMap<>(), env, new ArrayList<>());

//新建传输aux1->aux2
        Molecule molecule = new Molecule("a", 1);
        List<Molecule> molecules = new ArrayList<>();
        molecules.add(molecule);
        Transmission transmission = new Transmission("aux1", "aux2", molecules);

        env.addMembrane("aux1", aux1);
        env.addMembrane("aux1_1", aux1_1);
        env.addMembrane("aux2", aux2);
        env.addTransmission(transmission);

        env.run();
    }

    public static void addTest() {
        // 加载XML配置文件
        try {
            File xmlFile = new File("src/main/resources/config/test.xml");
            Config config = XmlToEntityConverter.convert(xmlFile);
            Env env = ConfigToEnvConverter.convert(config);
            env.run();
            // 使用config对象初始化环境
            // 这里你需要根据Config对象的结构来初始化Env对象
            // 例如，添加膜和传输等
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    public static void addCSNP() {
        // 加载XML配置文件
        try {
//            File xmlFile = new File("src/main/resources/config/cSNPMuit.xml");
            File xmlFile = new File("src/main/resources/cnn/computing_unit.xml");
            Config config = XmlToEntityConverter.convert(xmlFile);
            Env env = ConfigToEnvConverter.convert(config);
            env.run();
            // 使用config对象初始化环境
            // 这里你需要根据Config对象的结构来初始化Env对象
            // 例如，添加膜和传输等
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    public static void addCSNPNew() {
        // Load XML configuration file
        try {

            String baseFilePath="src/main/resources/cnn/";
            // 创建 DocumentBuilderFactory
            DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
            dbf.setNamespaceAware(true);
            dbf.setValidating(false);

            // 创建 DocumentBuilder
            DocumentBuilder documentBuilder = dbf.newDocumentBuilder();

/*            // 创建一个自定义的 EntityResolver 来解析外部实体
            documentBuilder.setEntityResolver((publicId, systemId) -> {
                if ("rule/computing_rule.xml".equals(systemId)) {
                    // 这里指定 "computing_rule.xml" 文件的加载方式
                    return new InputSource(new FileInputStream(new File(baseFilePath+"rule/computing_rule.xml")));
                }
                return null;  // 返回 null 表示不处理其他外部实体
            });*/

            // 解析 XML 文件
            FileInputStream inputStream = new FileInputStream(baseFilePath+"config_env.xml");
            Document doc = documentBuilder.parse(inputStream);

            // Convert XML to Config object
            Config config = XmlToEntityConverter.convertXML(doc);
            Env env = ConfigToEnvConverter.convert(config);
            String membraneSelectionStr = "blue_input1,aux1"
                    +",red_padding1"
                    +",yellow_padding1,aux_result";
            env.run(membraneSelectionStr);
            // Initialize the environment using the config object
            // Add membranes and transmissions as needed
        } catch (JAXBException e) {
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
