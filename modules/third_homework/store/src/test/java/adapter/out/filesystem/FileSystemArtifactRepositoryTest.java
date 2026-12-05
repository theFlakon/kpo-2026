package adapter.out.filesystem;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import domain.artifact.Artifact;
import domain.artifact.ArtifactId;
import domain.exception.StorageFailedException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import support.TestData;

@DisplayName("FileSystemArtifactRepository — файлы на диске")
class FileSystemArtifactRepositoryTest {

    private Artifact artifact(String name, int size) {
        return new Artifact(ArtifactId.random(), name, size, TestData.NOW);
    }

    @Test
    @DisplayName("метаданные и содержимое переживают повторное открытие каталога")
    void savedFileIsReadBackByNewRepository(@TempDir Path dir) {
        Artifact saved = artifact("Решение №1.zip", 5);
        byte[] content = TestData.bytes("12345");
        new FileSystemArtifactRepository(dir.resolve("nested"))
                .save(saved, content);

        FileSystemArtifactRepository reopened =
                new FileSystemArtifactRepository(dir.resolve("nested"));

        assertEquals(Optional.of(saved), reopened.find(saved.id()));
        assertArrayEquals(content, reopened.content(saved.id()));
    }

    @Test
    @DisplayName("пустой файл сохраняется и читается")
    void emptyContent(@TempDir Path dir) {
        FileSystemArtifactRepository repository =
                new FileSystemArtifactRepository(dir);
        Artifact saved = artifact("empty.zip", 0);

        repository.save(saved, new byte[0]);

        assertEquals(0, repository.content(saved.id()).length);
    }

    @Test
    @DisplayName("неизвестный идентификатор — пустой Optional")
    void unknownIdIsEmpty(@TempDir Path dir) {
        assertTrue(new FileSystemArtifactRepository(dir)
                .find(ArtifactId.random()).isEmpty());
    }

    @Test
    @DisplayName("имена на диске строятся из идентификатора, а не из имени клиента")
    void diskNamesDoNotContainClientName(@TempDir Path dir)
            throws IOException {
        FileSystemArtifactRepository repository =
                new FileSystemArtifactRepository(dir);
        Artifact saved = artifact("..evil.zip", 1);

        repository.save(saved, TestData.bytes("x"));

        try (Stream<Path> files = Files.list(dir)) {
            assertTrue(files.allMatch(path -> path.getFileName().toString()
                    .startsWith(saved.id().value().toString())));
        }
    }

    @Test
    @DisplayName("удаление убирает оба файла; повторное удаление не ошибка")
    void remove(@TempDir Path dir) throws IOException {
        FileSystemArtifactRepository repository =
                new FileSystemArtifactRepository(dir);
        Artifact saved = artifact("a.zip", 1);
        repository.save(saved, TestData.bytes("x"));

        repository.remove(saved.id());
        repository.remove(saved.id());

        assertFalse(repository.find(saved.id()).isPresent());
        try (Stream<Path> files = Files.list(dir)) {
            assertEquals(0, files.count());
        }
    }

    @Test
    @DisplayName("сбой диска — StorageFailedException")
    void ioFailureIsTranslated(@TempDir Path dir) throws IOException {
        Path file = Files.writeString(dir.resolve("not-a-dir"), "x");
        FileSystemArtifactRepository broken =
                new FileSystemArtifactRepository(file);
        Artifact saved = artifact("a.zip", 1);

        assertThrows(StorageFailedException.class,
                () -> broken.save(saved, TestData.bytes("x")));
        assertThrows(StorageFailedException.class,
                () -> broken.content(saved.id()));
    }
}
