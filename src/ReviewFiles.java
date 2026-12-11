import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

public class ReviewFiles {
    public void copy(Path source, Path destination) throws IOException {
        // Перед копированием проверяем, что по исходному пути есть обычный файл.
        if (!Files.isRegularFile(source)) {
            throw new IOException("Исходный файл недоступен: " + source);
        }
        // REPLACE_EXISTING позволяет обновить копию при повторном запуске.
        Files.copy(source, destination, StandardCopyOption.REPLACE_EXISTING);
    }

    public List<String> filterReviews(List<String> lines) {
        // В этот список попадут целые строки отзывов, которые прошли фильтр.
        List<String> selected = new ArrayList<>();

        for (String line : lines) {
            if (line.isBlank()) {
                continue;
            }

            // indexOf вернёт -1, если разделителя нет.
            int separator = line.indexOf(';');
            if (separator == -1) {
                System.out.println("Пропущена строка без разделителя: " + line);
                continue;
            }

            try {
                // substring берёт часть строки до разделителя, а parseDouble превращает её в число.
                double rating = Double.parseDouble(line.substring(0, separator).strip());
                // Для сравнения с порогом рейтинг должен быть конечным числом.
                if (!Double.isFinite(rating)) {
                    System.out.println("Неверный рейтинг: " + line);
                } else if (rating >= 4.0) {
                    selected.add(line);
                }
            } catch (NumberFormatException e) {
                // Вместо числа попался текст. Сообщаем об этом и переходим к следующему отзыву.
                System.out.println("Неверный рейтинг: " + line);
            }
        }

        return selected;
    }

    public List<String> listTextFiles(Path directory) throws IOException {
        List<String> fileNames = new ArrayList<>();
        // Шаблон *.txt отбирает имена с нужным расширением в текущей папке.
        // try с ресурсом закрывает DirectoryStream после цикла.
        try (DirectoryStream<Path> files = Files.newDirectoryStream(directory, "*.txt")) {
            for (Path file : files) {
                // Папка тоже может называться notes.txt, поэтому проверяем тип.
                if (Files.isRegularFile(file)) {
                    fileNames.add(file.getFileName().toString());
                }
            }
        }
        // Сортируем имена по алфавиту, чтобы порядок вывода был одинаковым.
        fileNames.sort(String::compareTo);
        return fileNames;
    }
}
