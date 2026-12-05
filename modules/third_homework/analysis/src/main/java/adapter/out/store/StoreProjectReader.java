package adapter.out.store;

import application.ArtifactMissingException;
import application.ProjectReader;
import application.StoreUnavailableException;
import domain.build.Project;
import domain.report.ArtifactId;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * Загружает файл из Store по HTTP и описывает его для правил проверки.
 *
 * <p>Это синхронный вызов: пока Store не ответил, сценарий анализа ждёт.
 * Ответ «404» означает, что файла нет ({@link ArtifactMissingException});
 * недоступность Store, таймаут и любая другая ошибка — это
 * {@link StoreUnavailableException}, и клиент получит внятное описание,
 * а не оборванное соединение.
 */
@RequiredArgsConstructor
public final class StoreProjectReader implements ProjectReader {

    /** HTTP-клиент с адресом Store и таймаутами. */
    @NonNull
    private final RestClient store;

    /** Разбор архивов. */
    @NonNull
    private final ArchiveDescriber archives;

    /**
     * {@inheritDoc}
     */
    @Override
    public Project read(@NonNull ArtifactId artifactId,
                        @NonNull String fileName) {
        return archives.describe(fileName, download(artifactId));
    }

    /**
     * Скачивает содержимое файла.
     *
     * @param id ссылка на файл
     * @return содержимое, возможно пустое
     */
    private byte[] download(ArtifactId id) {
        try {
            return store.get().uri("/files/{id}", id.value())
                    .exchange((request, response) -> {
                        HttpStatusCode status = response.getStatusCode();
                        if (status.value() == HttpStatus.NOT_FOUND.value()) {
                            throw new ArtifactMissingException(id.value());
                        }
                        if (status.isError()) {
                            throw new StoreUnavailableException(
                                    "ответил кодом " + status.value());
                        }
                        return response.getBody().readAllBytes();
                    });
        } catch (RestClientException e) {
            throw new StoreUnavailableException(e.getMessage(), e);
        }
    }
}
