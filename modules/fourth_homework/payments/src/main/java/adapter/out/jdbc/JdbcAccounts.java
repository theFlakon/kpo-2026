package adapter.out.jdbc;

import domain.account.Account;
import domain.account.AccountRepository;
import domain.shared.Money;
import domain.shared.UserId;
import java.util.Optional;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;

/**
 * Счета в таблице {@code accounts}.
 */
@RequiredArgsConstructor
public final class JdbcAccounts implements AccountRepository {

    /** Доступ к базе. */
    @NonNull
    private final JdbcClient jdbc;

    /**
     * {@inheritDoc}
     *
     * <p>Уникальность по {@code user_id} проверяет сама база: две
     * параллельные попытки открыть счёт не создадут два счёта.
     */
    @Override
    public boolean create(Account account) {
        return jdbc.sql("""
                INSERT INTO accounts (user_id, balance, version)
                VALUES (:user, :balance, :version)
                ON CONFLICT (user_id) DO NOTHING""")
                .param("user", account.userId().value())
                .param("balance", account.balance().amount())
                .param("version", account.version())
                .update() == 1;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<Account> find(UserId userId) {
        return jdbc.sql("""
                SELECT user_id, balance, version FROM accounts
                WHERE user_id = :user""")
                .param("user", userId.value())
                .query((rs, row) -> new Account(
                        new UserId(rs.getString("user_id")),
                        new Money(rs.getBigDecimal("balance")),
                        rs.getLong("version")))
                .optional();
    }

    /**
     * {@inheritDoc}
     *
     * <p>Одна инструкция {@code UPDATE ... WHERE version = :expected}
     * атомарна: из двух параллельных операций над одной версией
     * применится только одна, вторая получит 0 строк и повторит.
     */
    @Override
    public boolean compareAndSet(Account current, Account updated) {
        return jdbc.sql("""
                UPDATE accounts SET balance = :balance, version = :version
                WHERE user_id = :user AND version = :expected""")
                .param("balance", updated.balance().amount())
                .param("version", updated.version())
                .param("user", current.userId().value())
                .param("expected", current.version())
                .update() == 1;
    }
}
