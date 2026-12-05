package adapter.out.store;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import domain.build.Project;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import support.Zips;

@DisplayName("ArchiveDescriber — описание присланного файла")
class ArchiveDescriberTest {

    private final ArchiveDescriber describer =
            new ArchiveDescriber(100, 1_000_000);

    @Test
    @DisplayName("одиночный файл — проект из одного пути")
    void singleFile() {
        byte[] content = "class A {}".getBytes(StandardCharsets.UTF_8);

        Project project = describer.describe("A.java", content);

        assertEquals(List.of("A.java"), project.paths());
        assertEquals(content.length, project.size());
        assertTrue(project.readable());
    }

    @Test
    @DisplayName("ZIP: пути файлов, каталоги не считаются")
    void zipEntries() {
        byte[] zip = Zips.zip("src/", "", "src/Main.java", "class Main {}",
                "build.gradle.kts", "plugins {}");

        Project project = describer.describe("hw.ZIP", zip);

        assertTrue(project.readable());
        assertEquals(List.of("src/Main.java", "build.gradle.kts"),
                project.paths());
        assertEquals(zip.length, project.size());
    }

    @Test
    @DisplayName("кириллица в путях не делает архив нечитаемым")
    void cyrillicNames() {
        byte[] zip = Zips.zip("Решение/Main.java", "class Main {}");

        Project project = describer.describe("hw.zip", zip);

        assertTrue(project.readable());
        assertEquals(List.of("Main.java"), project.fileNames());
    }

    @Test
    @DisplayName("не ZIP под именем .zip и пустой .zip — нечитаемые")
    void notAnArchive() {
        assertFalse(describer.describe("hw.zip",
                "просто текст".getBytes(StandardCharsets.UTF_8)).readable());
        assertFalse(describer.describe("empty.zip", new byte[0]).readable());
    }

    @Test
    @DisplayName("повреждённый ZIP — нечитаемый, а не ошибка сервиса")
    void truncatedArchive() {
        String noise = new Random(42).ints(2_000, 'a', 'z' + 1)
                .collect(StringBuilder::new, StringBuilder::appendCodePoint,
                        StringBuilder::append).toString();
        byte[] zip = Zips.zip("A.java", noise);
        byte[] broken = Arrays.copyOf(zip, zip.length / 2);

        assertFalse(describer.describe("hw.zip", broken).readable());
    }

    @Test
    @DisplayName("слишком много файлов — нечитаемый")
    void tooManyEntries() {
        ArchiveDescriber small = new ArchiveDescriber(2, 1_000_000);
        byte[] zip = Zips.zip("a.java", "1", "b.java", "2", "c.java", "3");

        assertFalse(small.describe("hw.zip", zip).readable());
    }

    @Test
    @DisplayName("«бомба»: распаковка больше лимита — нечитаемый")
    void unpackedSizeLimit() {
        ArchiveDescriber small = new ArchiveDescriber(100, 1_000);
        byte[] zip = Zips.zip("big.txt", "a".repeat(5_000));

        assertFalse(small.describe("hw.zip", zip).readable());
    }
}
