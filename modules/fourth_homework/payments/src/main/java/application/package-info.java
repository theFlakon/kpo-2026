/**
 * Сценарии Payments и порты, через которые они работают с внешним миром.
 *
 * <p>Здесь нет ни Spring, ни SQL, ни RabbitMQ: транзакция — порт
 * {@link application.Transactions}, брокер — порт
 * {@link application.MessagePublisher}. Поэтому сценарии проверяются
 * тестами на fake-объектах, без базы и брокера.
 */
package application;
