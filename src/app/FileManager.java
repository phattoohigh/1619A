package app;

import java.io.*;

public class FileManager {
    public static void saveOrder(String data) {
        try (FileWriter fw = new FileWriter("order_history.txt", true)) {
            fw.write(data + "\n----------------------\n");
        } catch (IOException e) {
            System.out.println("⚠ Error saving order: " + e.getMessage());
        }
    }
}
