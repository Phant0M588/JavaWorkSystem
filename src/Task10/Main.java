package Task10;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in, StandardCharsets.UTF_8);
        try {
            if (args.length > 2) throw new IOException("Укажите папку и, при необходимости, имя файла.");

            if (args.length == 0) System.out.print("Путь к папке с Java-файлом: ");
            String directory = args.length == 0 ? input.nextLine().trim() : args[0];
            if (directory.startsWith("\"") && directory.endsWith("\"") && directory.length() > 1) {
                directory = directory.substring(1, directory.length() - 1);
            }
            if (directory.isBlank()) throw new IOException("Введите путь к папке.");

            Path folder = Path.of(directory).toAbsolutePath().normalize();
            Path file = chooseFile(folder, args.length == 2 ? args[1] : null, input);
            var result = JavaObfuscator.process(file);
            System.out.println("Готово: " + result.output());
            System.out.printf("Размер: %d → %d байт. Переименовано объявлений: %d.%n",
                    result.before(), result.after(), result.renamed());
        } catch (IOException | IllegalArgumentException | java.util.NoSuchElementException ex) {
            System.err.println("Ошибка: " + ex.getMessage());
        }
    }

    private static Path chooseFile(Path folder, String filename, Scanner input) throws IOException {
        if (!Files.isDirectory(folder)) throw new IOException("Папка не найдена: " + folder);
        List<Path> files;
        try (var entries = Files.list(folder)) {
            files = entries.filter(Files::isRegularFile)
                    .filter(file -> file.toString().endsWith(".java"))
                    .filter(file -> !List.of("module-info.java", "package-info.java")
                            .contains(file.getFileName().toString()))
                    .sorted().toList();
        }
        if (filename != null) {
            for (Path file : files) {
                if (file.getFileName().toString().equals(filename)) return file;
            }
            throw new IOException("Файл не найден: " + filename);
        }
        if (files.isEmpty()) throw new IOException("В этой папке нет подходящих .java-файлов.");
        if (files.size() == 1) return files.get(0);

        for (int i = 0; i < files.size(); i++) {
            System.out.println((i + 1) + ". " + files.get(i).getFileName());
        }
        System.out.print("Номер файла: ");
        int index = Integer.parseInt(input.nextLine().trim()) - 1;
        if (index < 0 || index >= files.size()) throw new IOException("Нет файла с таким номером.");
        return files.get(index);
    }
}