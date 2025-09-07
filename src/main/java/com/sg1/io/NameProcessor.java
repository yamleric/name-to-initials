package com.sg1.io;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

import com.sg1.logic.NameConverter;

public class NameProcessor {

    /** 从 Excel 第一列读取名字 */
    public static List<String> readNamesFromExcel(File excelFile) throws IOException {
        List<String> result = new ArrayList<>();
        try (FileInputStream fis = new FileInputStream(excelFile);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheetAt(0);
            for (Row row : sheet) {
                Cell cell = row.getCell(0);
                if (cell != null) {
                    String raw = cell.toString().trim();
                    if (!raw.isEmpty()) {
                        result.add(raw);
                    }
                }
            }
        }
        return result;
    }

    /** 将名字和拼音缩写写入 TXT */
    public static void writeToTxt(List<String> names, File outputFile) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(outputFile))) {
            for (String name : names) {
                String shortPinyin = NameConverter.toShortPinyin(name);
                writer.write(shortPinyin + ",1=" + name);
                writer.newLine();
            }
        }
    }

    /** 将名字和拼音缩写写入 Excel */
    public static void writeToExcel(List<String> names, File outputFile) throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("names");

        int rowIndex = 0;
        Row header = sheet.createRow(rowIndex++);
        header.createCell(0).setCellValue("中文姓名");
        header.createCell(1).setCellValue("拼音缩写");

        for (String name : names) {
            Row row = sheet.createRow(rowIndex++);
            row.createCell(0).setCellValue(name);
            row.createCell(1).setCellValue(NameConverter.toShortPinyin(name));
        }

        try (FileOutputStream fos = new FileOutputStream(outputFile)) {
            workbook.write(fos);
        }
        workbook.close();
    }
}
