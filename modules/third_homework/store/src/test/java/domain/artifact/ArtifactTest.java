package domain.artifact;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import domain.exception.InvalidFileNameException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import support.TestData;

@DisplayName("Artifact — сохранённый файл")
class ArtifactTest {

    private static Artifact named(String fileName) {
        return new Artifact(ArtifactId.random(), fileName, 10, TestData.NOW);
    }

    @ParameterizedTest(name = "«{0}» → solution.zip")
    @ValueSource(strings = {"solution.zip", "  solution.zip  ",
        "dir/solution.zip", "C:\\work\\hw\\solution.zip", "a/b\\c/solution.zip"})
    @DisplayName("в имени остаётся последний элемент пути")
    void keepsBaseName(String raw) {
        assertEquals("solution.zip", named(raw).fileName());
    }

    @ParameterizedTest(name = "пустое имя [{0}] отклоняется")
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "dir/", "\\"})
    @DisplayName("пустое имя недопустимо")
    void rejectsBlankName(String raw) {
        assertThrows(InvalidFileNameException.class, () -> named(raw));
    }

    @Test
    @DisplayName("слишком длинное имя недопустимо, граница допустима")
    void rejectsTooLongName() {
        String max = "a".repeat(Artifact.MAX_NAME_LENGTH);

        assertEquals(max, named(max).fileName());
        assertThrows(InvalidFileNameException.class, () -> named(max + "a"));
    }

    @Test
    @DisplayName("пустой файл допустим, отрицательный размер — нет")
    void validatesSize() {
        assertEquals(0, new Artifact(ArtifactId.random(), "a.zip", 0,
                TestData.NOW).size());
        assertThrows(IllegalArgumentException.class, () -> new Artifact(
                ArtifactId.random(), "a.zip", -1, TestData.NOW));
    }

    @Test
    @DisplayName("идентификаторы случайные и разные")
    void idsAreRandom() {
        assertNotEquals(ArtifactId.random(), ArtifactId.random());
    }
}
