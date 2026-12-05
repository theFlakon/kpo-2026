package adapter.in.web;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import application.Report;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import support.TestData;

@DisplayName("ReportPages — карточка билда и сводка")
class ReportPagesTest {

    @Test
    @DisplayName("карточка успешного билда: зелёная, с проверками и ссылкой на файл")
    void successCard() {
        Report report = TestData.report("Анна", "hw-1", true);

        String html = ReportPages.card(report);

        assertTrue(html.contains("class=\"ok\""));
        assertTrue(html.contains("Собралось"));
        assertTrue(html.contains("/artifacts/" + report.artifactId()));
        assertTrue(html.contains("Файл не пустой"));
        assertTrue(html.contains("/assignments/hw-1/reports/view"));
    }

    @Test
    @DisplayName("карточка неуспешного билда: красная, видно причину")
    void failedCard() {
        String html = ReportPages.card(TestData.report("Анна", "hw-1", false));

        assertTrue(html.contains("class=\"fail\""));
        assertTrue(html.contains("Не собралось"));
        assertTrue(html.contains("Нет исходников"));
    }

    @Test
    @DisplayName("текст от пользователя экранируется: разметка не исполняется")
    void userTextIsEscaped() {
        String html = ReportPages.card(TestData.report(
                "<script>alert(1)</script>", "hw-1", true));

        assertFalse(html.contains("<script>alert"));
        assertTrue(html.contains("&lt;script&gt;"));
    }

    @Test
    @DisplayName("сводка: счётчики, доля зелёных и строки по студентам")
    void summaryPage() {
        String html = ReportPages.summary(TestData.summary("hw-1",
                TestData.report("Анна", "hw-1", true),
                TestData.report("Борис", "hw-1", false)));

        assertTrue(html.contains("Всего сдач: <b>2</b>"));
        assertTrue(html.contains("width:50%"));
        assertTrue(html.contains("Анна"));
        assertTrue(html.contains("Борис"));
        assertTrue(html.contains("Есть исходный код"));
    }

    @Test
    @DisplayName("пустая сводка рисуется без деления на ноль")
    void emptySummary() {
        String html = ReportPages.summary(TestData.summary("hw-1"));

        assertTrue(html.contains("Всего сдач: <b>0</b>"));
        assertTrue(html.contains("width:0%"));
    }

    @Test
    @DisplayName("название задания в ссылке кодируется")
    void assignmentIsEncodedInLink() {
        String html = ReportPages.card(TestData.report("Анна", "ДЗ 1/2", true));

        assertTrue(html.contains("/assignments/%D0%94%D0%97%201%2F2/"));
    }
}
