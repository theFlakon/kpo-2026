package application;

import domain.build.Project;
import domain.report.ArtifactId;

/**
 * Получение присланной работы — выходной порт слоя приложения.
 *
 * <p>Сценарий анализа решает, что ему нужен проект по ссылке на файл,
 * а адаптер — откуда его взять (HTTP-вызов Store) и как разобрать.
 * В тестах порт подменяется заглушкой, и Store поднимать не нужно.
 */
@FunctionalInterface
public interface ProjectReader {

    /**
     * Загружает файл и описывает его для правил проверки.
     *
     * @param artifactId ссылка на файл в Store
     * @param fileName   имя файла
     * @return описание проекта
     * @throws ArtifactMissingException  если Store не знает такого файла
     * @throws StoreUnavailableException если Store недоступен или ответил
     *                                   ошибкой
     */
    Project read(ArtifactId artifactId, String fileName);
}
