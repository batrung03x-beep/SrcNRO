package resizeimages;

import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;
import javax.imageio.ImageIO;

public class RenameAndResizeImages {

    public static void main(String[] args) {
        String dirPathA = "C:\\Users\\ADMIN PC\\Downloads\\Resize\\1";
        String dirPathB = "C:\\Users\\ADMIN PC\\Downloads\\Resize\\2";
        String dirPathC = "C:\\Users\\ADMIN PC\\Downloads\\Resize\\3";
        int n = 15248;

        File directoryA = new File(dirPathA);
        File[] filesA = directoryA.listFiles((dir, name) -> name.toLowerCase().endsWith(".png"));

        if (filesA == null || filesA.length == 0) {
            System.out.println("Không tìm thấy file ảnh nào trong thư mục A.");
            return;
        }

        Arrays.sort(filesA, Comparator.comparingInt(f -> {
            try {
                return Integer.parseInt(f.getName().replaceAll("\\D+", ""));
            } catch (NumberFormatException e) {
                return Integer.MAX_VALUE;
            }
        }));

        // Tạo thư mục x1 đến x4 nếu chưa có
        for (int i = 1; i <= 4; i++) {
            createDirectoryIfNotExists(dirPathB + "\\x" + i);
        }

        Map<String, String> fileNames = new LinkedHashMap<>();

        for (int i = 0; i < filesA.length; i++) {
            File file = filesA[i];
            String fileName = file.getName();
            String newFileName = (n + i) + ".png";

            try {
                BufferedImage originalImage = ImageIO.read(file);
                if (originalImage == null) {
                    System.err.println("Không đọc được ảnh: " + fileName);
                    continue;
                }

                resizeAndSaveAllSizes(originalImage, dirPathB, (n + i) + "");
                Files.delete(file.toPath()); // Xoá file gốc sau khi xử lý
                fileNames.put(fileName, newFileName.replace(".png", ""));

                System.out.println("Đã đổi \"" + fileName + "\" thành \"" + newFileName + "\" và resize.");
            } catch (IOException e) {
                System.err.println("Lỗi khi xử lý file \"" + fileName + "\": " + e.getMessage());
            }
        }

        String jsonFileNames = buildJsonFileNames(fileNames);
        System.out.println("Danh sách đổi tên:\n" + jsonFileNames);

        try (DataOutputStream out = new DataOutputStream(
                new FileOutputStream(dirPathC + "/filename.json"))) {
            out.write(jsonFileNames.getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            System.err.println("Lỗi ghi file JSON: " + e.getMessage());
        }
    }

    private static void resizeAndSaveAllSizes(BufferedImage inputImage, String outputDir, String newFileName) {
        for (int i = 1; i <= 4; i++) {
            double scale = (double) i / 4.0;
            BufferedImage outputImage = (scale == 1.0) ? inputImage : resize(inputImage, scale);
            String subDir = outputDir + File.separator + "x" + i;
            saveImage(outputImage, subDir, newFileName);
        }
    }

    private static String buildJsonFileNames(Map<String, String> fileNames) {
        StringBuilder json = new StringBuilder("{\n");
        for (Map.Entry<String, String> entry : fileNames.entrySet()) {
            json.append("  \"").append(entry.getKey()).append("\": \"")
                .append(entry.getValue()).append("\",\n");
        }
        if (json.length() > 2) json.delete(json.length() - 2, json.length()); // Xóa dấu phẩy cuối
        json.append("\n}");
        return json.toString();
    }

    private static BufferedImage resize(BufferedImage image, double scale) {
        int newW = Math.max(1, (int) (image.getWidth() * scale));
        int newH = Math.max(1, (int) (image.getHeight() * scale));

        BufferedImage resized = new BufferedImage(newW, newH, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = resized.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(image.getScaledInstance(newW, newH, Image.SCALE_SMOOTH), 0, 0, null);
        g.dispose();
        return resized;
    }

    private static void saveImage(BufferedImage image, String folderPath, String name) {
        try {
            File folder = new File(folderPath);
            if (!folder.exists()) folder.mkdirs();

            File output = new File(folder, name + ".png");
            ImageIO.write(image, "png", output);
        } catch (IOException e) {
            System.err.println("Lỗi khi lưu ảnh: " + e.getMessage());
        }
    }

    private static void createDirectoryIfNotExists(String path) {
        File dir = new File(path);
        if (!dir.exists() && !dir.mkdirs()) {
            System.err.println("Không thể tạo thư mục: " + path);
        }
    }
}
