package application;

import java.io.Serial;
import lombok.Getter;

/**
 * Сервис отклонил запрос (4xx): некорректные данные или нет такого объекта.
 *
 * <p>Это ошибка клиента, а не сбой, поэтому веб-слой возвращает тот же
 * код и то же описание, что прислал сервис.
 */
@Getter
public final class DownstreamRejectedException extends GatewayException {

    /** Версия формы сериализации. */
    @Serial
    private static final long serialVersionUID = 1L;

    /** Название сервиса. */
    private final String service;

    /** Код, который вернул сервис. */
    private final int status;

    /** Описание ошибки от сервиса. */
    private final String detail;

    /**
     * Создаёт исключение.
     *
     * @param service название сервиса
     * @param status  код ответа сервиса
     * @param detail  описание ошибки от сервиса
     */
    public DownstreamRejectedException(String service, int status,
                                       String detail) {
        super(detail);
        this.service = service;
        this.status = status;
        this.detail = detail;
    }
}
