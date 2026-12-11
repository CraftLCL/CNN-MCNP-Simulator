package org.gawainli.csnp.web;

import org.gawainli.csnp.config.Config;
import org.gawainli.csnp.convert.ConfigToEnvConverter;
import org.gawainli.csnp.convert.XmlToEntityConverter;
import org.gawainli.csnp.entity.Env;
import org.w3c.dom.Document;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.FileInputStream;

/**
 * Web可视化入口 - 运行仿真后启动Web仪表板
 */
public class WebMain {

    public static void main(String[] args) {
        try {
            System.out.println("正在加载XML配置并运行仿真...");

            String baseFilePath = "src/main/resources/cnn/";
            DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
            dbf.setNamespaceAware(true);
            dbf.setValidating(false);
            DocumentBuilder documentBuilder = dbf.newDocumentBuilder();

            FileInputStream inputStream = new FileInputStream(baseFilePath + "config_env.xml");
            Document doc = documentBuilder.parse(inputStream);
            inputStream.close();

            Config config = XmlToEntityConverter.convertXML(doc);
            Env env = ConfigToEnvConverter.convert(config);

            // 不限制膜选择，记录所有膜的数据，由前端动态选择显示
            env.run(null);

            System.out.println("仿真完成，正在启动Web仪表板...");

            int port = 8080;
            if (args.length > 0) {
                try {
                    port = Integer.parseInt(args[0]);
                } catch (NumberFormatException e) {
                    // use default port
                }
            }

            DashboardServer server = new DashboardServer(env, port);
            server.start();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

