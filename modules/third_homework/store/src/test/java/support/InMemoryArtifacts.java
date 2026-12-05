package support;

import domain.artifact.Artifact;
import domain.artifact.ArtifactId;
import domain.artifact.ArtifactRepository;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Fake порта хранилища: всё в памяти, диск не нужен.
 */
public final class InMemoryArtifacts implements ArtifactRepository {

    /** Метаданные по идентификатору. */
    private final Map<ArtifactId, Artifact> metas = new HashMap<>();

    /** Содержимое по идентификатору. */
    private final Map<ArtifactId, byte[]> contents = new HashMap<>();

    @Override
    public void save(Artifact artifact, byte[] content) {
        metas.put(artifact.id(), artifact);
        contents.put(artifact.id(), content);
    }

    @Override
    public Optional<Artifact> find(ArtifactId id) {
        return Optional.ofNullable(metas.get(id));
    }

    @Override
    public byte[] content(ArtifactId id) {
        return contents.get(id);
    }

    @Override
    public void remove(ArtifactId id) {
        metas.remove(id);
        contents.remove(id);
    }

    /**
     * Сколько артефактов сохранено.
     *
     * @return число артефактов
     */
    public int count() {
        return metas.size();
    }
}
