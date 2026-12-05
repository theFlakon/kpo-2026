package support;

import application.Download;
import application.FileStore;
import application.StoredFile;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Fake порта Store: запоминает вызовы и умеет «ломаться».
 */
public final class FakeFileStore implements FileStore {

    /** Вызовы в порядке выполнения: {@code save}, {@code delete:<id>}. */
    public final List<String> calls = new ArrayList<>();

    /** Идентификатор, который «выдаёт» хранилище. */
    public final UUID storedId = UUID.randomUUID();

    /** Что бросить при сохранении; {@code null} — не бросать. */
    public RuntimeException saveFailure;

    /** Что бросить при удалении; {@code null} — не бросать. */
    public RuntimeException deleteFailure;

    @Override
    public StoredFile save(String fileName, byte[] content) {
        calls.add("save");
        if (saveFailure != null) {
            throw saveFailure;
        }
        return new StoredFile(storedId, fileName, content.length,
                TestData.NOW);
    }

    @Override
    public Download download(UUID id) {
        calls.add("download:" + id);
        return new Download("hw.zip", new byte[] {1, 2, 3});
    }

    @Override
    public void delete(UUID id) {
        calls.add("delete:" + id);
        if (deleteFailure != null) {
            throw deleteFailure;
        }
    }
}
