package application;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import domain.artifact.Artifact;
import domain.exception.InvalidFileNameException;
import domain.exception.UnknownArtifactException;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import support.InMemoryArtifacts;
import support.TestData;

@DisplayName("StorageService — хранение файлов")
class StorageServiceTest {

    private final InMemoryArtifacts repository = new InMemoryArtifacts();

    private final StorageService storage = new StorageService(repository,
            TestData.CLOCK);

    @Test
    @DisplayName("размер и время сохранения ставит сервис, файл скачивается")
    void storesAndReturnsFile() {
        byte[] content = TestData.bytes("исходники");

        Artifact artifact = storage.store("hw.zip", content);

        assertEquals("hw.zip", artifact.fileName());
        assertEquals(content.length, artifact.size());
        assertEquals(TestData.NOW, artifact.storedAt());
        ArtifactContent file = storage.download(artifact.id().value());
        assertEquals(artifact, file.artifact());
        assertArrayEquals(content, file.content());
        assertEquals(artifact, storage.artifact(artifact.id().value()));
    }

    @Test
    @DisplayName("пустой файл сохраняется: решать, годится ли он, — не дело Store")
    void storesEmptyFile() {
        Artifact artifact = storage.store("empty.zip", new byte[0]);

        assertEquals(0, artifact.size());
        assertEquals(0, storage.download(artifact.id().value()).content().length);
    }

    @Test
    @DisplayName("некорректное имя — ошибка, ничего не сохраняется")
    void invalidNameIsNotStored() {
        assertThrows(InvalidFileNameException.class,
                () -> storage.store("  ", TestData.bytes("x")));
        assertThrows(InvalidFileNameException.class,
                () -> storage.store(null, TestData.bytes("x")));

        assertEquals(0, repository.count());
    }

    @Test
    @DisplayName("неизвестный файл — UnknownArtifactException во всех сценариях")
    void unknownFile() {
        UUID id = UUID.randomUUID();

        assertThrows(UnknownArtifactException.class, () -> storage.artifact(id));
        assertThrows(UnknownArtifactException.class, () -> storage.download(id));
        assertThrows(UnknownArtifactException.class, () -> storage.delete(id));
    }

    @Test
    @DisplayName("удалённый файл больше не находится")
    void deleteRemovesFile() {
        UUID id = storage.store("hw.zip", TestData.bytes("x")).id().value();

        storage.delete(id);

        assertEquals(0, repository.count());
        assertThrows(UnknownArtifactException.class, () -> storage.artifact(id));
    }
}
