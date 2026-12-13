package adapter.in.web;

import domain.account.Account;
import java.math.BigDecimal;

/**
 * Счёт в ответе API.
 *
 * @param userId  владелец
 * @param balance баланс
 */
public record AccountResponse(String userId, BigDecimal balance) {

    /**
     * Переводит счёт в ответ.
     *
     * @param account счёт
     * @return ответ
     */
    public static AccountResponse of(Account account) {
        return new AccountResponse(account.userId().value(),
                account.balance().amount());
    }
}
