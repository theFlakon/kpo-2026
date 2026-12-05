package adapter.in.web;

import java.util.UUID;

/**
 * Тело запроса на проверку сдачи.
 *
 * <p>Поля не проверяются здесь: правила данных охраняет модель, и
 * отсутствующее поле даёт тот же ответ 400, что и некорректное.
 *
 * @param student    имя студента
 * @param assignmentId обозначение задания
 * @param artifactId идентификатор файла в Store
 * @param fileName   имя файла
 */
public record AnalyzeRequest(String student, String assignmentId,
                             UUID artifactId, String fileName) {
}
