package domain.report;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import domain.exception.InvalidTextException;
import domain.exception.MissingValueException;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import support.TestData;

@DisplayName("Submission и идентификаторы — проверка данных сдачи")
class SubmissionTest {

    private static Submission of(String student, String assignment,
                                 String fileName) {
        return new Submission(student, new AssignmentId(assignment),
                new ArtifactId(UUID.randomUUID()), fileName, TestData.NOW);
    }

    @Test
    @DisplayName("текстовые поля обрезаются по краям")
    void trimsTexts() {
        Submission submission = of("  Анна  ", " ДЗ-1 ", " hw.zip ");

        assertEquals("Анна", submission.student());
        assertEquals("ДЗ-1", submission.assignment().value());
        assertEquals("hw.zip", submission.fileName());
    }

    @Test
    @DisplayName("пустые и слишком длинные поля отклоняются")
    void rejectsInvalidTexts() {
        assertThrows(InvalidTextException.class, () -> of(" ", "hw", "a.zip"));
        assertThrows(InvalidTextException.class, () -> of(null, "hw", "a.zip"));
        assertThrows(InvalidTextException.class, () -> of("Анна", "", "a.zip"));
        assertThrows(InvalidTextException.class, () -> of("Анна", "hw", " "));
        assertThrows(InvalidTextException.class, () -> of(
                "a".repeat(Submission.MAX_STUDENT_LENGTH + 1), "hw", "a.zip"));
        assertThrows(InvalidTextException.class, () -> of("Анна",
                "a".repeat(AssignmentId.MAX_LENGTH + 1), "a.zip"));
    }

    @Test
    @DisplayName("ссылка на файл обязательна")
    void artifactIdIsRequired() {
        assertThrows(MissingValueException.class, () -> new ArtifactId(null));
    }
}
