package application;

import java.io.Serial;
import lombok.experimental.StandardException;

/**
 * Брокер не принял сообщение: оно остаётся в outbox до следующей попытки.
 */
@StandardException
public final class PublishFailedException extends RuntimeException {

    /** Версия формы сериализации. */
    @Serial
    private static final long serialVersionUID = 1L;
}
