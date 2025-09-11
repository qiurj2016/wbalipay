package org.taojing.createurl;

import com.google.zxing.*;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.*;

public class ImageQRCodeRecognizer {

    // 支持的图片格式
    private static final String[] SUPPORTED_EXTENSIONS = {"png", "jpg", "jpeg", "bmp", "gif"};

    public static void main(String[] args) {
        String directoryPath = "C:\\Users\\hp\\Desktop\\砍一刀\\code\\0911";

        try {
            // 获取目录下所有图片文件
            List<File> imageFiles = getImageFiles(directoryPath);

            if (imageFiles.isEmpty()) {
                System.out.println("指定目录下未找到图片文件");
                return;
            }

            System.out.println("找到 " + imageFiles.size() + " 个图片文件");

            // 创建输出文件
            File outputFile = createOutputFile(directoryPath);
            System.out.println("输出文件: " + outputFile.getAbsolutePath());

            // 使用PrintWriter写入文件
            try (PrintWriter writer = new PrintWriter(new FileWriter(outputFile))) {
                // 处理每个图片文件
                for (File imageFile : imageFiles) {
                    String fileNameWithoutExtension = getFileNameWithoutExtension(imageFile.getName());
                    String qrCodeText = "";

                    try {
                        BufferedImage image = ImageIO.read(imageFile);

                        // 识别二维码
                        qrCodeText = decodeQRCode(image);
                        if (qrCodeText == null) {
                            qrCodeText = ""; // 如果没有二维码，设置为空字符串
                        }

                    } catch (Exception e) {
                        System.err.println("处理文件 " + imageFile.getName() + " 时出错: " + e.getMessage());
                        qrCodeText = ""; // 出错时设置为空字符串
                    }

                    // 写入格式：文件名,qrCodeText
                    writer.println(fileNameWithoutExtension + "," + qrCodeText);
                    System.out.println("已处理: " + fileNameWithoutExtension);
                }
            }

            System.out.println("处理完成，结果已保存到: " + outputFile.getAbsolutePath());

        } catch (Exception e) {
            System.err.println("程序执行出错: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 创建输出文件
     */
    private static File createOutputFile(String imageDirectoryPath) throws IOException {
        // 获取图片目录的上一级目录
        File imageDir = new File(imageDirectoryPath);
        File parentDir = imageDir.getParentFile();

        if (parentDir == null || !parentDir.exists()) {
            throw new IOException("无法访问图片目录的上一级目录: " + imageDirectoryPath);
        }

        // 获取当前日期
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd");
        String dateStr = dateFormat.format(new Date());

        // 确定文件名和序号
        int fileNumber = 1;
        File outputFile;
        do {
            String fileName = dateStr + "-" + fileNumber + ".txt";
            outputFile = new File(parentDir, fileName);
            fileNumber++;
        } while (outputFile.exists());

        // 创建文件
        if (!outputFile.createNewFile()) {
            throw new IOException("无法创建输出文件: " + outputFile.getAbsolutePath());
        }

        return outputFile;
    }

    /**
     * 获取文件名（不包含扩展名）
     */
    private static String getFileNameWithoutExtension(String fileName) {
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex > 0) {
            return fileName.substring(0, dotIndex);
        }
        return fileName;
    }

    /**
     * 获取目录下所有图片文件
     */
    private static List<File> getImageFiles(String directoryPath) throws IOException {
        List<File> imageFiles = new ArrayList<>();
        Path path = Paths.get(directoryPath);

        if (!Files.exists(path) || !Files.isDirectory(path)) {
            throw new IOException("目录不存在或不是有效目录: " + directoryPath);
        }

        File directory = new File(directoryPath);
        File[] files = directory.listFiles();

        if (files != null) {
            for (File file : files) {
                if (file.isFile()) {
                    String fileName = file.getName().toLowerCase();
                    for (String ext : SUPPORTED_EXTENSIONS) {
                        if (fileName.endsWith("." + ext)) {
                            imageFiles.add(file);
                            break;
                        }
                    }
                }
            }
        }

        return imageFiles;
    }

    /**
     * 解码二维码
     */
    private static String decodeQRCode(BufferedImage image) {
        try {
            LuminanceSource source = new BufferedImageLuminanceSource(image);
            BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(source));

            Map<DecodeHintType, Object> hints = new EnumMap<>(DecodeHintType.class);
            hints.put(DecodeHintType.TRY_HARDER, Boolean.TRUE);
            hints.put(DecodeHintType.POSSIBLE_FORMATS, Arrays.asList(
                    BarcodeFormat.QR_CODE,
                    BarcodeFormat.DATA_MATRIX,
                    BarcodeFormat.AZTEC
            ));

            Result result = new MultiFormatReader().decode(bitmap, hints);
            return result.getText();
        } catch (NotFoundException e) {
            // 没有找到二维码是正常情况
            return null;
        } catch (Exception e) {
            System.err.println("二维码识别出错: " + e.getMessage());
            return null;
        }
    }
}