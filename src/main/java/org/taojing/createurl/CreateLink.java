package org.taojing.createurl;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

public class CreateLink {
    public static void main(String[] args) {
        // 指定文本文件路径
        String txtFilePath = "C:\\Users\\hp\\Desktop\\砍一刀\\code\\20250911-2.txt";
        Path txtPath = Paths.get(txtFilePath);
        Path outputDir = txtPath.getParent();

        // 存储已出现的shareKey用于唯一性校验
        Set<String> shareKeySet = new HashSet<>();
        // 存储有效数据
        List<String[]> excelData = new ArrayList<>();
        // 存储错误信息
        List<String> errorMessages = new ArrayList<>();

        // 读取文本文件内容
        List<String> lines = new ArrayList<>();
        try {
            lines = Files.readAllLines(txtPath);
        } catch (IOException e) {
            System.err.println("读取文件失败: " + e.getMessage());
            return;
        }

        // 正则表达式用于校验URL
        Pattern startPattern = Pattern.compile("^https://pages-fast\\.m\\.taobao\\.com.*");
        Pattern endPattern = Pattern.compile(".*CustomQRcode\\.farmkankanjia$");

        int lineNumber = 1;
        for (String line : lines) {
            String[] parts = line.split(",", 2);
            if (parts.length != 2) {
                errorMessages.add("第" + lineNumber + "行: 格式错误，缺少逗号分隔符 - " + line);
                lineNumber++;
                continue;
            }

            String recordId = parts[0].trim();
            String url = parts[1].trim();

            // 校验URL格式
            if (!startPattern.matcher(url).matches()) {
                errorMessages.add("第" + lineNumber + "行: URL必须以'https://pages-fast.m.taobao.com'开头 - " + url);
            } else if (!endPattern.matcher(url).matches()) {
                errorMessages.add("第" + lineNumber + "行: URL必须以'CustomQRcode.farmkankanjia'结尾 - " + url);
            } else {
                // 提取并校验shareKey
                String shareKey = extractShareKey(url);
                if (shareKey == null) {
                    errorMessages.add("第" + lineNumber + "行: 未找到shareKey参数 - " + url);
                } else if (shareKeySet.contains(shareKey)) {
                    errorMessages.add("第" + lineNumber + "行: shareKey重复 - " + shareKey + " - " + url);
                } else {
                    shareKeySet.add(shareKey);
                    try {
                        // 生成第二列内容
                        String encodedUrl = URLEncoder.encode(url, "UTF-8");
                        String col2 = "tbopen://m.taobao.com/tbopen/index.html?action=ali.open.nav&module=h5&bc_fl_src=tunion_mm_mm&h5Url=" + encodedUrl;

//                        System.out.println("\""+col2+"\",");
                        // 生成第三列内容
                        String encodedCol2 = URLEncoder.encode(col2, "UTF-8");
                        String col3 = "https://ace.tb.cn/t?smburl=" + encodedCol2;

                        excelData.add(new String[]{recordId, col2, col3});
                    } catch (Exception e) {
                        errorMessages.add("第" + lineNumber + "行: URL编码失败 - " + e.getMessage());
                    }
                }
            }
            lineNumber++;
        }

        // 输出所有错误信息到控制台
        if (!errorMessages.isEmpty()) {
            System.out.println("处理过程中发现错误:");
            for (String error : errorMessages) {
                System.out.println(error);
            }
        }

        // 生成Excel文件
        if (excelData.isEmpty()) {
            System.out.println("无有效数据生成Excel");
            return;
        }

        // 创建Excel工作簿
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Data");

            // 创建表头
            Row headerRow = sheet.createRow(0);
            headerRow.createCell(0).setCellValue("记录编号");
            headerRow.createCell(1).setCellValue("直达链接");
            headerRow.createCell(2).setCellValue("Universal Link");

            // 填充数据
            int rowNum = 1;
            for (String[] rowData : excelData) {
                Row row = sheet.createRow(rowNum++);
                for (int i = 0; i < rowData.length; i++) {
                    row.createCell(i).setCellValue(rowData[i]);
                }
            }

            // 自动调整列宽
            for (int i = 0; i < 3; i++) {
                sheet.autoSizeColumn(i);
            }

            // 生成唯一文件名
            String baseName = txtPath.getFileName().toString().replace(".txt", "");
            String fileName = getUniqueFileName(outputDir, baseName);
            Path excelPath = outputDir.resolve(fileName);

            // 保存Excel文件
            try (FileOutputStream fos = new FileOutputStream(excelPath.toFile())) {
                workbook.write(fos);
                System.out.println("文件生成成功: " + excelPath);
            }
        } catch (Exception e) {
            System.err.println("生成Excel失败: " + e.getMessage());
        }
    }

    // 从URL中提取shareKey参数值
    private static String extractShareKey(String url) {
        // 查找shareKey参数位置
        int shareKeyIndex = url.indexOf("shareKey=");
        if (shareKeyIndex == -1) {
            return null;
        }

        // 获取shareKey参数值
        String afterShareKey = url.substring(shareKeyIndex + 9); // 9是"shareKey="的长度
        int endIndex = afterShareKey.indexOf("&");
        if (endIndex == -1) {
            // 如果shareKey是最后一个参数
            endIndex = afterShareKey.length();
        }
        return afterShareKey.substring(0, endIndex);
    }

    // 生成唯一文件名
    private static String getUniqueFileName(Path dir, String baseName) {
        String fileName = baseName + ".xlsx";
        int count = 0;

        // 统计已存在的同名文件数量
        File[] files = dir.toFile().listFiles((d, name) ->
                name.startsWith(baseName) && name.endsWith(".xlsx")
        );

        if (files != null && files.length > 0) {
            fileName = baseName + "-" + (files.length - 1) + ".xlsx";
        }
        return fileName;
    }
}