import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        // Пути считаются от рабочей папки запуска. В ней должна быть папка data/v16.
        // resolve добавляет имя файла к пути папки.
        Path directory = Path.of("data", "v16");
        Path input = directory.resolve("reviews.txt");
        Path copy = directory.resolve("reviews_copy.txt");
        Path output = directory.resolve("output.txt");
        ReviewFiles reviewFiles = new ReviewFiles();

        try {
            // Сначала делаем отдельную копию входного файла.
            reviewFiles.copy(input, copy);
            System.out.println("Копия сохранена в " + copy);

            // Читаем файл в UTF-8. Каждый элемент списка — одна строка файла.
            List<String> lines = Files.readAllLines(input);
            printStatistics(lines);

            // Отбираем отзывы с рейтингом от 4 и целиком записываем их в output.txt.
            // При повторном запуске содержимое output.txt заменяется новым результатом.
            List<String> goodReviews = reviewFiles.filterReviews(lines);
            Files.write(output, goodReviews);
            System.out.println("Отзывов с рейтингом от 4: " + goodReviews.size());
            System.out.println("Результат сохранён в " + output);

            // Обходим папку после записи, чтобы в списке были и копия, и результат.
            System.out.println("\nТекстовые файлы в папке " + directory);
            for (String fileName : reviewFiles.listTextFiles(directory)) {
                System.out.println(fileName);
            }
        } catch (IOException e) {
            // если исходного файла нет или запись недоступна.
            System.out.println("Ошибка при работе с файлами: " + e.getMessage());
        }
    }

    private static void printStatistics(List<String> lines) {
        int words = 0;
        int characters = 0;

        for (String line : lines) {
            // Считаем символы вместе с пробелами, без переносов строк.
            characters += line.length();
            if (!line.isBlank()) {
                // strip убирает пробелы по краям. split делит строку по пробельным символам.
                // Длина полученного массива даёт количество слов в этой строке.
                words += line.strip().split("\\s+").length;
            }
        }

        // При чтении каждая строка файла стала отдельным элементом списка.
        System.out.println("Строк: " + lines.size());
        System.out.println("Слов: " + words);
        System.out.println("Символов: " + characters);
    }
}
