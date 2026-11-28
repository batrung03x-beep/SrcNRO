package resizeimages;

/**
 * @Author: ducvupro
 * @YouTube: Nguyen Duc Vu Entertainment
 *
 */

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

import org.json.JSONException;
import org.json.JSONObject;

public class DVP_Part {

    public static int idpart = 9999; // id part - đã mở giới hạn

    public static void main(String[] args) {
        String dirPathC = "C:\\Users\\ADMIN PC\\Downloads\\aaaaa\\c";
        String filePart = "C:\\Users\\ADMIN PC\\Downloads\\aaaaa\\NR_part";

        try {
            byte[] fileData = readFile(filePart);
            try (DataInputStream dis = new DataInputStream(new ByteArrayInputStream(fileData))) {
                int size = dis.readShort();
                Part[] parts = new Part[size];
                // Đọc dữ liệu từng part
                for (int i = 0; i < parts.length; i++) {
                    byte type = dis.readByte();
                    parts[i] = new Part(type);
                    for (int j = 0; j < parts[i].pi.length; j++) {
                        parts[i].pi[j] = new PartImage(dis.readShort(), dis.readByte(), dis.readByte());
                    }
                }

                // Đọc file JSON một lần ngoài vòng for
                String json = readJsonFile(dirPathC + "/filename.json");

                for (int i = 0; i < parts.length; i++) {
                    printPart(parts[i], json, i, parts[i].type);
                }
            }
        } catch (Exception e) {
            System.err.println("Lỗi tổng quát: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static String readJsonFile(String path) {
        try (FileInputStream in = new FileInputStream(path)) {
            byte[] data = new byte[in.available()];
            in.read(data);
            return new String(data, "UTF-8");
        } catch (IOException e) {
            System.err.println("Lỗi đọc file JSON: " + e.getMessage());
            return "{}";
        }
    }
    
    public static void printPart(Part part, String json, int index, int type) {
        try {
                boolean check = false;
                int id = 0;
                StringBuilder data = new StringBuilder();

                JSONObject jsonObject = new JSONObject(json);

            for (PartImage pi : part.pi) {
                try {
                    // Lấy id mới nếu có mapping trong json, nếu không lấy id cũ
                    id = Integer.parseInt(jsonObject.getString(pi.id + ".png"));
                    check = true;
                } catch (NumberFormatException | JSONException e) {
                    id = pi.id;
                }
                data.append("[").append(id).append(",").append(pi.dx).append(",").append(pi.dy).append("],");
            }

            if (data.length() > 0) {
                data.deleteCharAt(data.length() - 1); // xóa dấu phẩy cuối
            }

            if (check) {
                System.out.println("INSERT INTO `part`(`id`, `type`, `part`) VALUES ");
                System.out.println("('" + (idpart++) + "','" + type + "','" + "[" + data.toString() + "]" + "');");
            }
        } catch (Exception e) {
            System.err.println("Lỗi khi in part: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static byte[] readFile(String url) throws IOException {
        File file = new File(url);
        byte[] ab = new byte[(int) file.length()];
        try (FileInputStream fis = new FileInputStream(file)) {
            int readBytes = fis.read(ab);
            if (readBytes != ab.length) {
                throw new IOException("Không đọc đủ số byte cần thiết");
            }
        }
        return ab;
    }

    public static void writeFile(String url, byte[] ab) throws IOException {
        File f = new File(url);
        if (f.exists()) {
            f.delete();
        }
        f.createNewFile();
        try (FileOutputStream fos = new FileOutputStream(url)) {
            fos.write(ab);
        }
    }

    public static class PartImage {
        public int id;
        public byte dx;
        public byte dy;

        public PartImage(int id, byte dx, byte dy) {
            this.id = id;
            this.dx = dx;
            this.dy = dy;
        }
    }

    public static class Part {
        public int type;
        public PartImage[] pi;

        public Part(int type) {
            this.type = type;
            switch (type) {
                case 0 -> pi = new PartImage[3];
                case 1 -> pi = new PartImage[17];
                case 2 -> pi = new PartImage[14];
                case 3 -> pi = new PartImage[2];
                default -> pi = new PartImage[0];
            }
        }
    }
}
