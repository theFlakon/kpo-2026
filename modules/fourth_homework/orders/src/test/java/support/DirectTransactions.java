package support;

import application.Transactions;
import java.util.function.Supplier;

/**
 * «Транзакция», которая просто выполняет работу и считает вызовы.
 */
public final class DirectTransactions implements Transactions {

    /** Сколько транзакций начато. */
    public int started;

    @Override
    public <T> T inTransaction(Supplier<T> work) {
        started++;
        return work.get();
    }
}
