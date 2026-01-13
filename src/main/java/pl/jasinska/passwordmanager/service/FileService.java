package pl.jasinska.passwordmanager.service;

import pl.jasinska.passwordmanager.model.PasswordEntry;

import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

public class FileService {

    private static final String FILE_NAME = "passwords.txt";

    public static void save(List<PasswordEntry> data) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(Path.of(FILE_NAME))) {
            for (PasswordEntry e : data) {
                writer.write(e.getService() + "|" + e.getLogin() + "|" + e.getPassword());
                writer.newLine();
            }
        }
    }

    public static List<PasswordEntry> load() throws IOException {
        List<PasswordEntry> list = new ArrayList<>();
        Path path = Path.of(FILE_NAME);
        if (!Files.exists(path)) return list;

        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|", 3);
                if (parts.length == 3) {
                    list.add(new PasswordEntry(parts[0], parts[1], parts[2]));
                }
            }
        }
        return list;
    }
}
