package application;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Отчёт о сборке, как его отдаёт Analysis и как Gateway отдаёт клиенту.
 *
 * <p>Gateway не переосмысливает отчёт: форма JSON — контракт Analysis,
 * а Gateway его транслирует.
 *
 * @param id          идентификатор отчёта
 * @param student     имя студента
 * @param assignmentId обозначение задания
 * @param artifactId  идентификатор файла в Store
 * @param fileName    имя файла
 * @param submittedAt момент сдачи
 * @param builtAt     момент завершения проверки
 * @param status      итог: {@code SUCCESS} или {@code FAILED}
 * @param success     флаг «успешная проверка»
 * @param checks      результаты проверок
 */
public record Report(UUID id, String student, String assignmentId,
                     UUID artifactId, String fileName, Instant submittedAt,
                     Instant builtAt, String status, boolean success,
                     List<Check> checks) {
}
