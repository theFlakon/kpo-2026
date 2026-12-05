package domain.report;

import domain.shared.Texts;
import java.time.Instant;
import lombok.NonNull;

/**
 * Сдача: кто, когда, по какому заданию и какой файл прислал.
 *
 * <p>Объект-значение внутри {@link BuildReport}.
 *
 * @param student     имя студента без пробелов по краям
 * @param assignment  задание
 * @param artifactId  ссылка на файл в Store
 * @param fileName    имя файла, как его сохранил Store
 * @param submittedAt момент сдачи
 */
public record Submission(String student, @NonNull AssignmentId assignment,
                         @NonNull ArtifactId artifactId, String fileName,
                         @NonNull Instant submittedAt) {

    /** Наибольшая допустимая длина имени студента. */
    public static final int MAX_STUDENT_LENGTH = 100;

    /** Наибольшая допустимая длина имени файла. */
    public static final int MAX_FILE_NAME_LENGTH = 255;

    /**
     * Проверяет и нормализует текстовые поля.
     *
     * @throws domain.exception.InvalidTextException если имя студента
     *                                               или файла некорректно
     */
    public Submission {
        student = Texts.requireText(student, "Имя студента",
                MAX_STUDENT_LENGTH);
        fileName = Texts.requireText(fileName, "Имя файла",
                MAX_FILE_NAME_LENGTH);
    }
}
