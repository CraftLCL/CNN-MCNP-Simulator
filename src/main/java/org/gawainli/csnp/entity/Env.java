package org.gawainli.csnp.entity;

import lombok.Getter;
import org.gawainli.csnp.util.ExcelReporter;
import org.gawainli.csnp.util.JsonReporter;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Env {
    @Getter
    private final Map<String, Membrane> membranes;
    @Getter
    private final List<Transmission> transmissions;
    private final List<MoleculeInput> moleculeInputs;
    private PrintWriter writer;
    private ExcelReporter excelReporter;
    @Getter
    private JsonReporter jsonReporter;

    public Env() throws IOException {
        this.membranes = new HashMap<>();
        this.transmissions = new ArrayList<>();
        this.moleculeInputs = new ArrayList<>();
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        this.writer = new PrintWriter(new FileWriter("output_" + timestamp + ".txt"), true);
        System.setOut(new PrintStream(new FileOutputStream("output_" + timestamp + ".txt")));
    }


    public void addMembrane(String name, Membrane membrane) {
        membranes.put(name, membrane);
    }

    public void addTransmission(Transmission transmission) {
        transmissions.add(transmission);
    }

    public void addMoleculeInput(MoleculeInput moleculeInput) {
        moleculeInputs.add(moleculeInput);
    }
    //执行环境中所有膜的appleRules方法,定义一个for循环，一次循环为一个时间拍，每个时间拍中，所有膜都会执行一次applyRules方法。
    public void run(String membraneSelectionStr) throws Exception {
        List<String> membraneNames = new ArrayList<>(membranes.keySet());
        excelReporter = new ExcelReporter(membraneNames, membraneSelectionStr);
        jsonReporter = new JsonReporter(membraneNames, membraneSelectionStr);

        int step = 0;
        boolean rulesApplied;
        do {

            rulesApplied = false;
            for (Membrane membrane : membranes.values()) {
                rulesApplied = membrane.applyRules() || rulesApplied;
            }
            if (rulesApplied|| step < moleculeInputs.size()) {
                StringBuilder outputCollector = new StringBuilder();
                if(rulesApplied){
                    for (Membrane membrane : membranes.values()) {
                        membrane.generateProducts();
                        // 收集每个膜的输出信息
                        String membraneOutput = membrane.getAndClearOutputInfo();
                        if (!membraneOutput.isEmpty()) {
                            if (!outputCollector.isEmpty()) {
                                outputCollector.append("; ");
                            }
                            outputCollector.append(membraneOutput);
                        }
                    }

                }
                // 在每个时间拍发送分子
                if (step < moleculeInputs.size()) {
                    moleculeInputs.get(step).sendMolecules(this);
                    rulesApplied = true;
                }
                step++;
                System.out.println("Finish Step " + step);

                // 将步骤输出信息记录到Excel和JSON
                excelReporter.recordStep(step, membranes, outputCollector.toString());
                jsonReporter.recordStep(step, membranes, outputCollector.toString());
            }

        } while (rulesApplied);
        System.out.println("No more rules can be applied. Simulation ends.");
        System.out.println("Simulation finished after " + step + " steps.");
        // 保存Excel报告
        excelReporter.saveToFile();
    }

    public void run() throws Exception {
        run(null);
    }
}
