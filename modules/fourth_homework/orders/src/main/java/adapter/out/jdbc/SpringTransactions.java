package adapter.out.jdbc;

import application.Transactions;
import java.util.function.Supplier;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Транзакции базы данных через {@link TransactionTemplate}.
 *
 * <p>Все репозитории работают с одним {@code DataSource}, поэтому их
 * запросы внутри {@link #inTransaction} — одна транзакция PostgreSQL.
 */
@RequiredArgsConstructor
public final class SpringTransactions implements Transactions {

    /** Шаблон транзакций Spring. */
    @NonNull
    private final TransactionTemplate template;

    /**
     * {@inheritDoc}
     */
    @Override
    public <T> T inTransaction(Supplier<T> work) {
        return template.execute(status -> work.get());
    }
}
