package passwordgenerator;

import java.io.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

public class StorageManager {
    private static final String FILE_NAME = "passwords_history.dat";

    public static void saveHistory(PasswordHistory history) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME))) {
            for (PasswordEntry entry : history.getEntries()) {
                String encodedPw = Base64.getEncoder().encodeToString(entry.getPassword().getBytes());
                writer.println(encodedPw + "|" + entry.getStrength().name() + "|" + entry.getTimestamp());
            }
        } catch (IOException e) {
            System.err.println("Failed to save history: " + e.getMessage());
        }
    }

    public static void loadHistory(PasswordHistory history) {
        File file = new File(FILE_NAME);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length == 3) {
                    String password = new String(Base64.getDecoder().decode(parts[0]));
                    PasswordStrength.Strength strength = PasswordStrength.Strength.valueOf(parts[1]);
                    LocalDateTime timestamp = LocalDateTime.parse(parts[2]);
                    history.addEntry(new PasswordEntry(password, strength, timestamp));
                }
            }
        } catch (Exception e) {
            System.err.println("Failed to load history: " + e.getMessage());
        }
    }

    public static void exportToText(PasswordHistory history, File file) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
            writer.println("SafePass History Export");
            writer.println("=======================");
            for (PasswordEntry entry : history.getEntries()) {
                writer.println(entry.toString());
            }
        } catch (IOException e) {
            System.err.println("Failed to export: " + e.getMessage());
        }
    }
}
