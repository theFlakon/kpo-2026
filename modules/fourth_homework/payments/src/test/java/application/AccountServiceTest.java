package application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static support.TestData.rub;

import domain.exception.AccountAlreadyExistsException;
import domain.exception.InsufficientFundsException;
import domain.exception.InvalidValueException;
import domain.exception.UnknownAccountException;
import domain.shared.Money;
import domain.shared.UserId;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import support.InMemoryAccounts;

@DisplayName("AccountService — счёт и баланс")
class AccountServiceTest {

    private final InMemoryAccounts repository = new InMemoryAccounts();

    private final AccountService service = new AccountService(repository);

    @Test
    @DisplayName("счёт открывается пустым; второй счёт открыть нельзя")
    void openOnce() {
        assertEquals(BigDecimal.ZERO.setScale(2),
                service.open("anna").balance().amount());

        assertThrows(AccountAlreadyExistsException.class,
                () -> service.open("anna"));
    }

    @Test
    @DisplayName("пополнение увеличивает баланс")
    void topUp() {
        service.open("anna");
        service.topUp("anna", rub("100"));
        service.topUp("anna", rub("0.50"));

        assertEquals(new Money(rub("100.50")),
                service.balance("anna").balance());
    }

    @Test
    @DisplayName("ошибки: нет счёта, неположительная сумма, нет пользователя")
    void errors() {
        assertThrows(UnknownAccountException.class,
                () -> service.balance("ghost"));
        assertThrows(UnknownAccountException.class,
                () -> service.topUp("ghost", rub("1")));
        service.open("anna");
        assertThrows(InvalidValueException.class,
                () -> service.topUp("anna", rub("-5")));
        assertThrows(InvalidValueException.class,
                () -> service.balance(" "));
    }

    @Test
    @DisplayName("списание при нехватке денег не меняет баланс")
    void withdrawWithoutMoney() {
        service.open("anna");
        service.topUp("anna", rub("10"));

        assertThrows(InsufficientFundsException.class, () -> service.withdraw(
                new UserId("anna"), new Money(rub("11"))));
        assertEquals(new Money(rub("10")), service.balance("anna").balance());
    }

    @Nested
    @DisplayName("параллельные операции (Compare-and-Swap)")
    class Concurrency {

        private static final int THREADS = 8;

        @Test
        @DisplayName("параллельные пополнения не теряются")
        void parallelTopUpsAreNotLost() throws Exception {
            service.open("anna");
            int perThread = 200;

            List<Integer> applied = runInParallel(() -> {
                int ok = 0;
                for (int i = 0; i < perThread; i++) {
                    try {
                        service.topUp("anna", rub("1"));
                        ok++;
                    } catch (ConcurrentUpdateException e) {
                        // допустимо: операция не применена, клиент повторит
                    }
                }
                return ok;
            });

            int total = applied.stream().mapToInt(Integer::intValue).sum();
            assertTrue(total > 0);
            assertEquals(new Money(BigDecimal.valueOf(total)),
                    service.balance("anna").balance());
        }

        @Test
        @DisplayName("параллельные списания не уводят баланс в минус")
        void parallelWithdrawalsNeverOverdraw() throws Exception {
            service.open("anna");
            service.topUp("anna", rub("100"));
            Money price = new Money(rub("30"));

            List<Integer> paid = runInParallel(() -> {
                try {
                    service.withdraw(new UserId("anna"), price);
                    return 1;
                } catch (InsufficientFundsException
                         | ConcurrentUpdateException e) {
                    return 0;
                }
            });

            int succeeded = paid.stream().mapToInt(Integer::intValue).sum();
            assertTrue(succeeded <= 3);
            assertEquals(new Money(rub("100").subtract(
                            rub("30").multiply(BigDecimal.valueOf(succeeded)))),
                    service.balance("anna").balance());
        }

        private List<Integer> runInParallel(
                Callable<Integer> task) throws Exception {
            CountDownLatch start = new CountDownLatch(1);
            List<Future<Integer>> futures = new ArrayList<>();
            try (ExecutorService pool = Executors.newFixedThreadPool(THREADS)) {
                for (int i = 0; i < THREADS; i++) {
                    futures.add(pool.submit(() -> {
                        start.await();
                        return task.call();
                    }));
                }
                start.countDown();
                List<Integer> results = new ArrayList<>();
                for (Future<Integer> future : futures) {
                    results.add(future.get());
                }
                return results;
            }
        }
    }
}
