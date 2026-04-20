package com.company;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class FileOperations { //
    public static void save(String fileName, String data) { // сохраняет новый файл.
        try {
            Files.writeString(Path.of(fileName), data);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static String load(String fileName) {
        try {
            return Files.readString(Path.of(fileName));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static void saveList(String fileName, List<String> data) {
        try {
            Files.write(Path.of(fileName), data);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static List<String> loadList(String fileName) { // чтение файла
        try {
            return Files.readAllLines(Path.of(fileName));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static void addLine(String fileName, String data) { // добавляет новые данные в конец файла
        try {
            BufferedWriter writer = new BufferedWriter(new FileWriter(fileName, true));
            writer.write(data);
            writer.newLine();
            writer.close();
        } catch (IOException e) {
            throw new RuntimeException();
        }
    }

    public static void saveLog(String data) { // логирование действий
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");
        String line = LocalDateTime.now().format(formatter) + "; " + data;
        addLine("log.txt", line);
        System.out.println(line);
    }
}
