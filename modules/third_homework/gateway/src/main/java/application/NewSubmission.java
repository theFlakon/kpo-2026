package application;

import java.util.UUID;

/**
 * Запрос к Analysis на проверку сохранённого файла.
 *
 * @param student    имя студента
 * @param assignmentId обозначение задания
 * @param artifactId идентификатор файла в Store
 * @param fileName   имя файла
 */
public record NewSubmission(String student, String assignmentId,
                            UUID artifactId, String fileName) {
}
