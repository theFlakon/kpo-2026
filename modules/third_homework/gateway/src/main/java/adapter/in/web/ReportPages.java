package adapter.in.web;

import application.AssignmentReports;
import application.Check;
import application.Report;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import org.springframework.web.util.HtmlUtils;
import org.springframework.web.util.UriUtils;

/**
 * Визуализация отчётов: «карточка билда» и сводка по заданию в HTML.
 *
 * <p>Страницы самодостаточны (стили внутри, скриптов нет), поэтому их
 * можно открыть в браузере или сохранить как есть. Любой текст из отчёта
 * экранируется: имя студента и файла приходят от пользователя.
 */
public final class ReportPages {

    /** Формат времени на страницах. */
    private static final DateTimeFormatter TIME = DateTimeFormatter
            .ofPattern("yyyy-MM-dd HH:mm:ss 'UTC'").withZone(ZoneOffset.UTC);

    /** Сколько процентов в целом. */
    private static final int HUNDRED = 100;

    /** Общие стили страниц. */
    private static final String STYLE = """
            body{font-family:system-ui,sans-serif;background:#f4f5f7;\
            margin:0;padding:24px;color:#1f2933}
            main{max-width:760px;margin:0 auto;background:#fff;\
            border-radius:12px;padding:24px;\
            box-shadow:0 2px 8px rgba(0,0,0,.08)}
            main.ok{border-top:8px solid #2e9e5b}
            main.fail{border-top:8px solid #d64545}
            .badge{font-size:1.4em;font-weight:700}
            .ok .badge,.ok-text{color:#2e9e5b}
            .fail .badge,.fail-text{color:#d64545}
            dl{display:grid;grid-template-columns:140px 1fr;gap:6px 12px}
            dt{color:#7b8794}dd{margin:0}
            ul{list-style:none;padding:0}
            li{padding:8px 0;border-bottom:1px solid #e4e7eb}
            li small{display:block;color:#616e7c;margin-left:24px}
            table{width:100%;border-collapse:collapse}
            th,td{text-align:left;padding:8px;border-bottom:1px solid #e4e7eb}
            tr.ok td:first-child{border-left:4px solid #2e9e5b}
            tr.fail td:first-child{border-left:4px solid #d64545}
            .bar{height:14px;background:#d64545;border-radius:7px;\
            overflow:hidden}
            .bar div{height:100%;background:#2e9e5b}
            a{color:#2f6fed}
            """;

    /**
     * Закрытый конструктор: класс содержит только статические методы.
     */
    private ReportPages() {
    }

    /**
     * «Карточка билда»: итог, данные о сдаче и список проверок.
     *
     * @param report отчёт
     * @return HTML-страница
     */
    public static String card(Report report) {
        String css = report.success() ? "ok" : "fail";
        StringBuilder html = new StringBuilder(head("Билд: "
                + report.student()));
        html.append("<main class=\"").append(css).append("\">")
                .append("<div class=\"badge\">")
                .append(report.success() ? "✅ Собралось" : "❌ Не собралось")
                .append("</div><h1>").append(escape(report.assignmentId()))
                .append("</h1><dl>")
                .append(row("Студент", escape(report.student())))
                .append(row("Файл", "<a href=\"/artifacts/"
                        + report.artifactId() + "\">"
                        + escape(report.fileName()) + "</a>"))
                .append(row("Сдано", time(report.submittedAt())))
                .append(row("Проверено", time(report.builtAt())))
                .append(row("Отчёт", report.id().toString()))
                .append("</dl><h2>Проверки</h2><ul>");
        for (Check check : report.checks()) {
            html.append("<li class=\"")
                    .append(check.passed() ? "ok-text" : "fail-text")
                    .append("\">").append(check.passed() ? "✓" : "✗")
                    .append(" <b>").append(escape(check.rule()))
                    .append("</b><small>").append(escape(check.message()))
                    .append("</small></li>");
        }
        html.append("</ul><p><a href=\"/assignments/")
                .append(UriUtils.encodePathSegment(report.assignmentId(),
                        StandardCharsets.UTF_8))
                .append("/reports/view\">Сводка по заданию</a></p>")
                .append("</main></body></html>");
        return html.toString();
    }

    /**
     * Сводка по заданию: счётчики, полоса «зелёное/красное» и таблица сдач.
     *
     * @param summary сводка
     * @return HTML-страница
     */
    public static String summary(AssignmentReports summary) {
        int green = summary.total() == 0 ? 0
                : summary.successful() * HUNDRED / summary.total();
        StringBuilder html = new StringBuilder(head("Задание "
                + summary.assignmentId()));
        html.append("<main><h1>").append(escape(summary.assignmentId()))
                .append("</h1><p>Всего сдач: <b>").append(summary.total())
                .append("</b> · <span class=\"ok-text\">собралось: <b>")
                .append(summary.successful())
                .append("</b></span> · <span class=\"fail-text\">"
                        + "не собралось: <b>")
                .append(summary.failed()).append("</b></span></p>")
                .append("<div class=\"bar\"><div style=\"width:")
                .append(green).append("%\"></div></div>")
                .append("<table><tr><th>Студент</th><th>Итог</th>"
                        + "<th>Не пройдено</th><th>Сдано</th></tr>");
        for (Report report : summary.reports()) {
            html.append("<tr class=\"")
                    .append(report.success() ? "ok" : "fail").append("\"><td>")
                    .append(escape(report.student())).append("</td><td><a "
                            + "href=\"/reports/").append(report.id())
                    .append("/card\">")
                    .append(report.success() ? "✅ собралось"
                            : "❌ не собралось")
                    .append("</a></td><td>").append(failedChecks(report))
                    .append("</td><td>").append(time(report.submittedAt()))
                    .append("</td></tr>");
        }
        html.append("</table></main></body></html>");
        return html.toString();
    }

    /**
     * Названия непройденных проверок через запятую.
     *
     * @param report отчёт
     * @return названия или «—», если все проверки пройдены
     */
    private static String failedChecks(Report report) {
        String failed = String.join(", ", report.checks().stream()
                .filter(check -> !check.passed()).map(Check::rule)
                .map(ReportPages::escape).toList());
        return failed.isEmpty() ? "—" : failed;
    }

    /**
     * Начало страницы: заголовок и стили.
     *
     * @param title заголовок вкладки
     * @return HTML до тега {@code <body>} включительно
     */
    private static String head(String title) {
        return "<!DOCTYPE html><html lang=\"ru\"><head><meta charset=\"utf-8\">"
                + "<title>" + escape(title) + "</title><style>" + STYLE
                + "</style></head><body>";
    }

    /**
     * Строка списка «название — значение»; значение уже экранировано.
     *
     * @param name  название
     * @param value значение в виде HTML
     * @return HTML строки
     */
    private static String row(String name, String value) {
        return "<dt>" + name + "</dt><dd>" + value + "</dd>";
    }

    /**
     * Форматирует момент времени.
     *
     * @param instant момент
     * @return текст для страницы
     */
    private static String time(Instant instant) {
        return instant == null ? "—" : TIME.format(instant);
    }

    /**
     * Экранирует текст для вставки в HTML.
     *
     * @param text текст от пользователя или сервиса
     * @return безопасный HTML
     */
    private static String escape(String text) {
        return HtmlUtils.htmlEscape(text == null ? "" : text);
    }
}
