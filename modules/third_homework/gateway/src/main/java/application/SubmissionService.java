package application;

import java.util.UUID;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Сценарии сдачи: принять работу и отдать сохранённый файл.
 *
 * <p>Приём работы — оркестрация двух синхронных вызовов:
 * сохранить файл в Store, затем попросить Analysis его проверить.
 * Если второй шаг не удался, файл уже лежит в Store без отчёта; чтобы
 * не копить такие «осиротевшие» файлы, Gateway удаляет его
 * (компенсация, «лёгкая сага»). Ошибка компенсации не скрывает исходную
 * ошибку.
 */
@Slf4j
@RequiredArgsConstructor
public final class SubmissionService {

    /** Хранилище файлов. */
    @NonNull
    private final FileStore files;

    /** Анализ сборки. */
    @NonNull
    private final BuildAnalysis analysis;

    /**
     * Принимает работу: сохраняет файл и проверяет его.
     *
     * @param student      имя студента
     * @param assignmentId обозначение задания
     * @param fileName     имя файла
     * @param content      содержимое файла, возможно пустое
     * @return отчёт о сборке
     * @throws InvalidSubmissionException если запрос неполный
     * @throws GatewayException           если Store или Analysis недоступен
     *                                    или отклонил запрос
     */
    public Report submit(String student, String assignmentId, String fileName,
                         @NonNull byte[] content) {
        require(student, "Поле student обязательно");
        require(assignmentId, "Поле assignmentId обязательно");
        require(fileName, "Файл обязателен: у него нет имени");
        StoredFile stored = files.save(fileName, content);
        try {
            return analysis.analyze(new NewSubmission(student, assignmentId,
                    stored.id(), stored.fileName()));
        } catch (GatewayException e) {
            discard(stored.id());
            throw e;
        }
    }

    /**
     * Отдаёт сохранённый файл сдачи.
     *
     * @param id идентификатор файла
     * @return имя и содержимое
     * @throws GatewayException если Store недоступен или файла нет
     */
    public Download file(UUID id) {
        return files.download(id);
    }

    /**
     * Удаляет файл, у которого не появился отчёт.
     *
     * @param id идентификатор файла
     */
    private void discard(UUID id) {
        try {
            files.delete(id);
        } catch (GatewayException e) {
            log.warn("Компенсация не удалась: файл {} остался в Store: {}",
                    id, e.getMessage());
        }
    }

    /**
     * Проверяет, что поле запроса не пустое.
     *
     * @param value   значение
     * @param message сообщение об ошибке
     */
    private static void require(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new InvalidSubmissionException(message);
        }
    }
}
