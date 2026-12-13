package support;

import application.MessagePublisher;
import application.OutboxMessage;
import application.PublishFailedException;
import java.util.ArrayList;
import java.util.List;

/**
 * Брокер, который запоминает сообщения и умеет отказывать.
 */
public final class RecordingPublisher implements MessagePublisher {

    /** Принятые сообщения по порядку. */
    public final List<OutboxMessage> published = new ArrayList<>();

    /** Сколько сообщений принять до отказа; отрицательное — без отказов. */
    public int acceptBeforeFailure = -1;

    @Override
    public void publish(OutboxMessage message) {
        if (acceptBeforeFailure == published.size()) {
            throw new PublishFailedException("брокер недоступен");
        }
        published.add(message);
    }
}
