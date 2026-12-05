package domain.artifact;

import java.util.UUID;
import lombok.NonNull;

/**
 * Идентификатор артефакта.
 *
 * <p>Объект-значение: отдельный тип вместо {@code UUID}, чтобы идентификатор
 * файла нельзя было перепутать с идентификатором чего-то другого.
 * Идентификатор случайный, поэтому хранилище не обязано хранить счётчик,
 * а по имени файла нельзя обратиться к чужому файлу.
 *
 * @param value значение идентификатора
 */
public record ArtifactId(@NonNull UUID value) {

    /**
     * Создаёт новый случайный идентификатор.
     *
     * @return идентификатор
     */
    public static ArtifactId random() {
        return new ArtifactId(UUID.randomUUID());
    }
}
