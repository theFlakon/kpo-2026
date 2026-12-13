package application;

import domain.account.Account;
import domain.account.AccountRepository;
import domain.exception.AccountAlreadyExistsException;
import domain.exception.UnknownAccountException;
import domain.shared.Money;
import domain.shared.UserId;
import java.math.BigDecimal;
import java.util.function.UnaryOperator;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

/**
 * Сценарии работы со счётом: открыть, пополнить, списать, узнать баланс.
 *
 * <p>Любое изменение баланса — цикл Compare-and-Swap: прочитать снимок,
 * вычислить новый, записать «если версия не изменилась», иначе повторить
 * на свежем снимке. Параллельные пополнения и списания не теряют друг
 * друга, и баланс не уходит в минус. Блокировок в коде нет: атомарность
 * обеспечивает одна инструкция хранилища.
 */
@RequiredArgsConstructor
public final class AccountService {

    /** Сколько раз повторять операцию, если счёт меняют параллельно. */
    static final int MAX_ATTEMPTS = 100;

    /** Хранилище счетов. */
    @NonNull
    private final AccountRepository accounts;

    /**
     * Открывает счёт.
     *
     * @param userId пользователь
     * @return новый пустой счёт
     * @throws AccountAlreadyExistsException если счёт уже есть
     */
    public Account open(String userId) {
        UserId user = new UserId(userId);
        Account account = Account.open(user);
        if (!accounts.create(account)) {
            throw new AccountAlreadyExistsException(
                    "У пользователя " + user + " уже есть счёт");
        }
        return account;
    }

    /**
     * Пополняет счёт.
     *
     * @param userId пользователь
     * @param amount сумма пополнения
     * @return счёт после пополнения
     */
    public Account topUp(String userId, BigDecimal amount) {
        Money money = Money.positive(amount);
        return change(new UserId(userId), account -> account.deposit(money));
    }

    /**
     * Списывает деньги. Не доступен через API: вызывается оплатой заказа.
     *
     * @param user   пользователь
     * @param amount сумма списания
     * @return счёт после списания
     */
    public Account withdraw(UserId user, Money amount) {
        return change(user, account -> account.withdraw(amount));
    }

    /**
     * Возвращает счёт с балансом.
     *
     * @param userId пользователь
     * @return счёт
     */
    public Account balance(String userId) {
        return find(new UserId(userId));
    }

    /**
     * Цикл Compare-and-Swap.
     *
     * @param user   пользователь
     * @param change вычисление нового снимка по текущему
     * @return записанный снимок
     */
    private Account change(UserId user, UnaryOperator<Account> change) {
        for (int attempt = 0; attempt < MAX_ATTEMPTS; attempt++) {
            Account current = find(user);
            Account updated = change.apply(current);
            if (accounts.compareAndSet(current, updated)) {
                return updated;
            }
        }
        throw new ConcurrentUpdateException("Счёт пользователя " + user
                + " слишком часто меняется параллельно, повторите запрос");
    }

    /**
     * Ищет счёт.
     *
     * @param user пользователь
     * @return счёт
     */
    private Account find(UserId user) {
        return accounts.find(user).orElseThrow(() ->
                new UnknownAccountException("У пользователя " + user
                        + " нет счёта"));
    }
}
