package domain.account;

import domain.shared.UserId;
import java.util.Optional;

/**
 * Хранилище счетов.
 */
public interface AccountRepository {

    /**
     * Сохраняет новый счёт, если у пользователя его ещё нет.
     *
     * @param account новый счёт
     * @return {@code false}, если счёт у пользователя уже был
     */
    boolean create(Account account);

    /**
     * Ищет счёт пользователя.
     *
     * @param userId пользователь
     * @return счёт, если есть
     */
    Optional<Account> find(UserId userId);

    /**
     * Атомарно заменяет снимок счёта, если он не изменился с момента
     * чтения (Compare-and-Swap по версии).
     *
     * @param current прочитанный снимок
     * @param updated новый снимок
     * @return {@code false}, если счёт успел измениться: операцию нужно
     *         повторить на свежем снимке
     */
    boolean compareAndSet(Account current, Account updated);
}
