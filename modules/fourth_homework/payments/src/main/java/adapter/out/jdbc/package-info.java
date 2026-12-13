/**
 * Выходной адаптер: PostgreSQL через {@code JdbcClient}.
 *
 * <p>SQL написан явно, чтобы было видно, на чём держатся гарантии:
 * уникальные ключи для идемпотентности и условный {@code UPDATE}
 * для Compare-and-Swap. Схема — {@code schema.sql}.
 */
package adapter.out.jdbc;
