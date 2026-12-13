package adapter.in.web;

import application.AccountService;
import java.net.URI;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

/**
 * Счёт пользователя: создать, пополнить, посмотреть баланс.
 *
 * <p>Все сценарии синхронные: ответ приходит после записи в базу.
 */
@RestController
@RequiredArgsConstructor
public final class AccountController {

    /** Заголовок с пользователем. */
    public static final String USER_ID = "X-User-Id";

    /** Сценарии счёта. */
    @NonNull
    private final AccountService accounts;

    /**
     * Создаёт счёт.
     *
     * @param userId пользователь
     * @return 201 и пустой счёт
     */
    @PostMapping("/accounts")
    public ResponseEntity<AccountResponse> open(
            @RequestHeader(USER_ID) String userId) {
        AccountResponse account = AccountResponse.of(accounts.open(userId));
        return ResponseEntity.created(URI.create("/accounts/balance"))
                .body(account);
    }

    /**
     * Пополняет счёт.
     *
     * @param userId  пользователь
     * @param request сумма пополнения
     * @return счёт после пополнения
     */
    @PostMapping("/accounts/top-up")
    public AccountResponse topUp(@RequestHeader(USER_ID) String userId,
                                 @RequestBody TopUpRequest request) {
        return AccountResponse.of(accounts.topUp(userId, request.amount()));
    }

    /**
     * Показывает баланс.
     *
     * @param userId пользователь
     * @return счёт с балансом
     */
    @GetMapping("/accounts/balance")
    public AccountResponse balance(@RequestHeader(USER_ID) String userId) {
        return AccountResponse.of(accounts.balance(userId));
    }
}
