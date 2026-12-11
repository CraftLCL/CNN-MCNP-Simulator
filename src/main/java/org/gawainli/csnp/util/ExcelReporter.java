package org.gawainli.csnp.util;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.gawainli.csnp.entity.Membrane;
import org.gawainli.csnp.entity.Molecule;

import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class ExcelReporter {
    private Workbook workbook;
    private Sheet sheet;
    private int rowIndex = 0;
    private Map<String, Integer> membraneColumnMap;
    private List<String> selectedMembranes;
    private final int outputColumnIndex; // 输出列索引
    // 默认构造函数，包含所有膜
    public ExcelReporter(List<String> allMembraneNames) {
        this(allMembraneNames, null);
    }

    // 新增构造函数，支持指定膜列表
    public ExcelReporter(List<String> allMembraneNames, String membraneSelectionStr) {
        workbook = new XSSFWorkbook();
        sheet = workbook.createSheet("模拟结果");
        membraneColumnMap = new HashMap<>();

        // 如果提供了膜选择字符串，解析它
        if (membraneSelectionStr != null && !membraneSelectionStr.trim().isEmpty()) {
            selectedMembranes = Arrays.asList(membraneSelectionStr.split(","));
            // 移除空格
            selectedMembranes = selectedMembranes.stream()
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .toList();
        } else {
            // 否则使用所有膜
            selectedMembranes = new ArrayList<>(allMembraneNames);
        }

        // 创建标题行
        Row headerRow = sheet.createRow(rowIndex++);
        Cell stepCell = headerRow.createCell(0);
        stepCell.setCellValue("时间");

        int columnIndex = 1;
        for (String membraneName : selectedMembranes) {
            if (allMembraneNames.contains(membraneName)) {
                Cell cell = headerRow.createCell(columnIndex);
                cell.setCellValue(membraneName);
                membraneColumnMap.put(membraneName, columnIndex);
                columnIndex++;
            }
        }
        // 添加Output列在最后
        outputColumnIndex = columnIndex;
        Cell outputCell = headerRow.createCell(outputColumnIndex);
        outputCell.setCellValue("Output");
    }

    public void recordStep(int step, Map<String, Membrane> membranes, String outputInfo) {
        Row row = sheet.createRow(rowIndex++);
        row.createCell(0).setCellValue(step);

        for (String membraneName : selectedMembranes) {
            Membrane membrane = membranes.get(membraneName);
            Integer column = membraneColumnMap.get(membraneName);

            if (membrane != null && column != null) {
                Cell cell = row.createCell(column);
                cell.setCellValue(formatMolecules(membrane.getMolecules()));
            }
        }
        // 添加输出信息到最后一列
        Cell outputCell = row.createCell(outputColumnIndex);
        outputCell.setCellValue(outputInfo);
    }
    // 原有方法保持不变，但增加一个无输出信息的版本以保持兼容性
    public void recordStep(int step, Map<String, Membrane> membranes) {
        recordStep(step, membranes, "");
    }

    private String formatMolecules(Map<String, Molecule> molecules) {
        StringBuilder sb = new StringBuilder();

        // 使用Java 8 Stream收集有效分子
        List<Molecule> validMolecules = molecules.values().stream()
                .filter(m -> m.getCount() > 0)
                .toList();

        for (int i = 0; i < validMolecules.size(); i++) {
            Molecule molecule = validMolecules.get(i);
            sb.append(molecule.getName()).append("^").append(molecule.getCount());

            if (i < validMolecules.size() - 1) {
                sb.append(" ");
            }
        }

        return sb.toString();
    }

    public void saveToFile() throws IOException {
        // 自动调整列宽
        for (int i = 0; i <= membraneColumnMap.size(); i++) {
            sheet.autoSizeColumn(i);
        }

        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String fileName = "simulation_results_" + timestamp + ".xlsx";

        try (FileOutputStream fileOut = new FileOutputStream(fileName)) {
            workbook.write(fileOut);
        }

        System.out.println("Excel报告已保存: " + fileName);
    }
}