package org.taojing.createurl;


import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class FileContentProcessor {
    public static void main(String[] args) {
        String filePath = "C:\\Users\\hp\\Desktop\\砍一刀\\link\\0826\\link26.txt";
        File inputFile = new File(filePath);

        if (!inputFile.exists()) {
            System.err.println("输入文件不存在: " + filePath);
            return;
        }

        try {
            List<String> lines = Files.readAllLines(inputFile.toPath());
            List<String> outputLines = new ArrayList<>();

            // 使用迭代器处理，跳过空行
            Iterator<String> iterator = lines.iterator();
            while (iterator.hasNext()) {
                // 获取URL行（跳过空行）
                String urlLine = "";
                while (iterator.hasNext()) {
                    urlLine = iterator.next().trim();
                    if (!urlLine.isEmpty()) break;
                }
                if (urlLine.isEmpty()) break;  // 没有更多数据

                // 获取标记行（跳过空行）
                String codeLine = "";
                while (iterator.hasNext()) {
                    codeLine = iterator.next().trim();
                    if (!codeLine.isEmpty()) break;
                }
                if (codeLine.isEmpty()) break;  // 没有配对的标记行

                // 组成新行
                outputLines.add(codeLine + "," + urlLine);
            }

            if (outputLines.isEmpty()) {
                System.err.println("没有找到有效数据");
                return;
            }

            // 生成新文件名
            String newFilePath = generateNewFilePath(inputFile);

            // 写入新文件
            Files.write(Paths.get(newFilePath), outputLines);
            System.out.println("文件已生成: " + newFilePath);

        } catch (IOException e) {
            System.err.println("处理文件时出错: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static String generateNewFilePath(File originalFile) {
        String baseName = originalFile.getName();
        String dir = originalFile.getParent();
        int counter = 1;

        while (true) {
            String newFileName = baseName.replace(".txt", "") +
                    (counter == 1 ? "-1.txt" : "-" + counter + ".txt");
            File newFile = new File(dir, newFileName);

            if (!newFile.exists()) {
                return newFile.getPath();
            }
            counter++;
        }
    }
}