package domain.report;

import domain.shared.Texts;

/**
 * Задание, по которому сдают работу: «ДЗ-1», «hw-3».
 *
 * @param value обозначение задания без пробелов по краям
 */
public record AssignmentId(String value) {

    /** Наибольшая допустимая длина обозначения. */
    public static final int MAX_LENGTH = 50;

    /**
     * Проверяет и нормализует обозначение.
     *
     * @throws domain.exception.InvalidTextException если обозначение пустое
     *                                               или слишком длинное
     */
    public AssignmentId {
        value = Texts.requireText(value, "Задание", MAX_LENGTH);
    }
}
