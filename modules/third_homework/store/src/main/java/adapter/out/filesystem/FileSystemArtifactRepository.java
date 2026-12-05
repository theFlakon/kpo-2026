package adapter.out.filesystem;

import domain.artifact.Artifact;
import domain.artifact.ArtifactId;
import domain.artifact.ArtifactRepository;
import domain.exception.StorageFailedException;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Optional;
import java.util.Properties;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

/**
 * Артефакты в каталоге на диске сервера.
 *
 * <p>Каждый артефакт — два файла: {@code <id>.bin} с содержимым и
 * {@code <id>.properties} с метаданными. Имена на диске строятся только из
 * идентификатора, поэтому исходное имя файла от клиента не может привести
 * к выходу за каталог хранилища. Метаданные пишутся последними:
 * артефакт «появляется» только когда содержимое уже записано целиком.
 * Каталог можно смонтировать как том Docker, и файлы переживут
 * перезапуск контейнера.
 */
@RequiredArgsConstructor
public final class FileSystemArtifactRepository implements ArtifactRepository {

    /** Суффикс файла с содержимым. */
    private static final String CONTENT_SUFFIX = ".bin";

    /** Суффикс файла с метаданными. */
    private static final String META_SUFFIX = ".properties";

    /** Ключ имени файла в метаданных. */
    private static final String NAME_KEY = "fileName";

    /** Ключ размера в метаданных. */
    private static final String SIZE_KEY = "size";

    /** Ключ момента сохранения в метаданных. */
    private static final String STORED_AT_KEY = "storedAt";

    /** Каталог хранилища; создаётся при первой записи. */
    @NonNull
    private final Path root;

    /**
     * {@inheritDoc}
     */
    @Override
    public void save(@NonNull Artifact artifact, @NonNull byte[] content) {
        try {
            Files.createDirectories(root);
            Files.write(file(artifact.id(), CONTENT_SUFFIX), content);
            Properties meta = new Properties();
            meta.setProperty(NAME_KEY, artifact.fileName());
            meta.setProperty(SIZE_KEY, Long.toString(artifact.size()));
            meta.setProperty(STORED_AT_KEY, artifact.storedAt().toString());
            try (Writer writer = Files.newBufferedWriter(
                    file(artifact.id(), META_SUFFIX),
                    StandardCharsets.UTF_8)) {
                meta.store(writer, null);
            }
        } catch (IOException e) {
            throw new StorageFailedException(
                    "сохранить файл " + artifact.id().value(), e);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<Artifact> find(@NonNull ArtifactId id) {
        Path metaFile = file(id, META_SUFFIX);
        if (!Files.exists(metaFile)) {
            return Optional.empty();
        }
        Properties meta = new Properties();
        try (Reader reader = Files.newBufferedReader(metaFile,
                StandardCharsets.UTF_8)) {
            meta.load(reader);
        } catch (IOException e) {
            throw new StorageFailedException(
                    "прочитать описание файла " + id.value(), e);
        }
        return Optional.of(new Artifact(id, meta.getProperty(NAME_KEY),
                Long.parseLong(meta.getProperty(SIZE_KEY)),
                Instant.parse(meta.getProperty(STORED_AT_KEY))));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public byte[] content(@NonNull ArtifactId id) {
        try {
            return Files.readAllBytes(file(id, CONTENT_SUFFIX));
        } catch (IOException e) {
            throw new StorageFailedException(
                    "прочитать файл " + id.value(), e);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void remove(@NonNull ArtifactId id) {
        try {
            Files.deleteIfExists(file(id, META_SUFFIX));
            Files.deleteIfExists(file(id, CONTENT_SUFFIX));
        } catch (IOException e) {
            throw new StorageFailedException(
                    "удалить файл " + id.value(), e);
        }
    }

    /**
     * Путь к файлу артефакта в каталоге хранилища.
     *
     * @param id     идентификатор
     * @param suffix суффикс файла
     * @return путь
     */
    private Path file(ArtifactId id, String suffix) {
        return root.resolve(id.value() + suffix);
    }
}
