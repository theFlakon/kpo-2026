package application;

import domain.exception.InsufficientFundsException;
import domain.exception.InvalidValueException;
import domain.exception.UnknownAccountException;
import domain.payment.Payment;
import domain.payment.PaymentRepository;
import domain.shared.Money;
import domain.shared.UserId;
import java.time.Clock;
import java.util.List;
import java.util.UUID;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Оплата заказов: Transactional Inbox + Outbox и идемпотентное списание.
 *
 * <p>Два шага, как на схеме задания:
 * <ol>
 *   <li>{@link #receive} — сообщение из брокера сохраняется в inbox
 *       (повтор с тем же {@code messageId} отбрасывается), после чего
 *       брокеру можно отправить подтверждение;</li>
 *   <li>{@link #processPending} — каждый запрос из inbox обрабатывается
 *       в <b>одной</b> транзакции: списание, запись оплаты, событие
 *       в outbox и отметка «обработано». Упади сервис посередине —
 *       не сохранится ничего, и запрос будет обработан заново.</li>
 * </ol>
 * Деньги за заказ списываются не больше одного раза: оплата хранится
 * по ключу заказа, и запрос для уже оплаченного заказа (даже с другим
 * {@code messageId}) ничего не списывает.
 */
@Slf4j
@RequiredArgsConstructor
public final class PaymentService {

    /** Сколько запросов обрабатывать за один проход. */
    static final int BATCH_SIZE = 50;

    /** Принятые запросы. */
    @NonNull
    private final InboxRepository inbox;

    /** Итоги оплат. */
    @NonNull
    private final PaymentRepository payments;

    /** Счета. */
    @NonNull
    private final AccountService accounts;

    /** События для Orders. */
    @NonNull
    private final Outbox outbox;

    /** Транзакции хранилища. */
    @NonNull
    private final Transactions transactions;

    /** Часы. */
    @NonNull
    private final Clock clock;

    /**
     * Transactional Inbox, часть 1: сохраняет запрос на оплату.
     *
     * @param request запрос из брокера
     * @return {@code false}, если это повтор уже принятого сообщения
     * @throws InvalidValueException если сообщение некорректно: повторять
     *                               его бессмысленно
     */
    public boolean receive(PaymentRequested request) {
        validate(request);
        boolean added = transactions.inTransaction(() ->
                inbox.add(request, clock.instant()));
        if (!added) {
            log.info("Повтор сообщения {}: уже в inbox", request.messageId());
        }
        return added;
    }

    /**
     * Transactional Inbox, часть 2: обрабатывает накопленные запросы.
     *
     * @return сколько запросов обработано
     */
    public int processPending() {
        List<PaymentRequested> batch = inbox.pending(BATCH_SIZE);
        for (PaymentRequested request : batch) {
            transactions.run(() -> process(request));
        }
        return batch.size();
    }

    /**
     * Обрабатывает один запрос; вызывается внутри транзакции.
     *
     * @param request запрос
     */
    private void process(PaymentRequested request) {
        if (payments.exists(request.orderId())) {
            log.info("Заказ {} уже оплачивался: повторного списания нет",
                    request.orderId());
        } else {
            Payment payment = pay(request);
            payments.save(payment);
            outbox.add(new PaymentResult(UUID.randomUUID(), payment.orderId(),
                    payment.success(), payment.reason()));
        }
        inbox.markProcessed(request.messageId(), clock.instant());
    }

    /**
     * Пытается списать деньги за заказ.
     *
     * @param request запрос
     * @return итог оплаты: успешный или с причиной неуспеха
     */
    private Payment pay(PaymentRequested request) {
        UserId user = new UserId(request.userId());
        Money amount = Money.positive(request.amount());
        try {
            accounts.withdraw(user, amount);
            return Payment.succeeded(request.orderId(), user, amount,
                    clock.instant());
        } catch (UnknownAccountException | InsufficientFundsException e) {
            return Payment.failed(request.orderId(), user, amount,
                    e.getMessage(), clock.instant());
        }
    }

    /**
     * Проверяет сообщение до сохранения: некорректное не должно попасть
     * в inbox, иначе оно будет вечно падать при обработке.
     *
     * @param request запрос
     */
    private static void validate(PaymentRequested request) {
        if (request.messageId() == null || request.orderId() == null) {
            throw new InvalidValueException(
                    "В сообщении нет messageId или orderId");
        }
        new UserId(request.userId());
        Money.positive(request.amount());
    }
}
