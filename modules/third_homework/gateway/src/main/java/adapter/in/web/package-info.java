/**
 * Входной адаптер: публичный REST API и HTML-страницы Gateway.
 *
 * <p>Контроллеры переводят HTTP в вызовы сценариев,
 * {@link adapter.in.web.ReportPages} рисует отчёты, а
 * {@link adapter.in.web.ApiExceptionHandler} переводит исключения
 * в ответы с кодом и понятным описанием (формат RFC 9457 Problem Details).
 */
package adapter.in.web;
