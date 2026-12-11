import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ReviewFilesTest {
    private final ReviewFiles reviewFiles = new ReviewFiles();

    @Test
    void keepsReviewsWithRatingAtLeastFour() {
        // Проверяем границу 4, дробную оценку и несколько строк с ошибками.
        List<String> lines = List.of(
                "3.9;Ниже порога",
                "4;Ровно четыре",
                "4.5;Хороший отзыв; с уточнением",
                "ошибка;Неверный рейтинг",
                "Строка без разделителя",
                "Infinity;Некорректное число"
        );

        assertEquals(List.of("4;Ровно четыре", "4.5;Хороший отзыв; с уточнением"),
                reviewFiles.filterReviews(lines));
    }

    @Test
    void copiesFile(@TempDir Path directory) throws IOException {
        // JUnit создаёт временную папку. В ней проверяем замену старой копии.
        Path source = directory.resolve("reviews.txt");
        Path copy = directory.resolve("reviews_copy.txt");
        Files.writeString(source, "5;Отличный товар");
        Files.writeString(copy, "Старая копия");

        reviewFiles.copy(source, copy);

        assertEquals(Files.readString(source), Files.readString(copy));
    }

    @Test
    void reportsMissingSource(@TempDir Path directory) {
        Path source = directory.resolve("missing.txt");
        Path copy = directory.resolve("copy.txt");

        // Ожидаем, что при попытке скопировать отсутствующий файл возникнет IOException.
        assertThrows(IOException.class, () -> reviewFiles.copy(source, copy));
    }

    @Test
    void listsOnlyTextFilesFromCurrentDirectory(@TempDir Path directory) throws IOException {
        // Среди примеров есть .log, папка с именем на .txt и файл внутри этой папки.
        Files.createFile(directory.resolve("reviews.txt"));
        Files.createFile(directory.resolve("output.txt"));
        Files.createFile(directory.resolve("notes.log"));
        Path nested = Files.createDirectory(directory.resolve("folder.txt"));
        Files.createFile(nested.resolve("inside.txt"));

        assertEquals(List.of("output.txt", "reviews.txt"), reviewFiles.listTextFiles(directory));
    }
}
