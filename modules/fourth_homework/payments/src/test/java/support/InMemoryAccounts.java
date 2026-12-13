package support;

import domain.account.Account;
import domain.account.AccountRepository;
import domain.shared.UserId;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Счета в памяти с настоящим Compare-and-Swap.
 *
 * <p>{@link ConcurrentHashMap#replace(Object, Object, Object)} атомарно
 * заменяет значение, только если оно равно ожидаемому, — та же семантика,
 * что у {@code UPDATE ... WHERE version = :expected} в базе. Поэтому
 * на этом fake можно честно проверять параллельные операции.
 */
public final class InMemoryAccounts implements AccountRepository {

    /** Счета по пользователю. */
    private final Map<UserId, Account> accounts = new ConcurrentHashMap<>();

    @Override
    public boolean create(Account account) {
        return accounts.putIfAbsent(account.userId(), account) == null;
    }

    @Override
    public Optional<Account> find(UserId userId) {
        return Optional.ofNullable(accounts.get(userId));
    }

    @Override
    public boolean compareAndSet(Account current, Account updated) {
        return accounts.replace(current.userId(), current, updated);
    }
}
