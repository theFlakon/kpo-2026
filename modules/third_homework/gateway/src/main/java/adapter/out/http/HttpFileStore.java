package adapter.out.http;

import application.Download;
import application.FileStore;
import application.StoredFile;
import java.util.UUID;
import lombok.NonNull;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.web.client.RestClient;

/**
 * Store по HTTP: загрузка multipart-запросом, скачивание и удаление.
 */
public final class HttpFileStore implements FileStore {

    /** Название сервиса в сообщениях об ошибках. */
    public static final String SERVICE = "store";

    /** Имя файла, если Store не прислал своего. */
    private static final String DEFAULT_NAME = "file";

    /** Имя поля формы с файлом. */
    private static final String FILE_PART = "file";

    /** Общая обработка сбоев. */
    private final Downstream store;

    /**
     * Создаёт адаптер.
     *
     * @param client HTTP-клиент с адресом Store и таймаутами
     */
    public HttpFileStore(@NonNull RestClient client) {
        this.store = new Downstream(SERVICE, client);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public StoredFile save(@NonNull String fileName, @NonNull byte[] content) {
        MultipartBodyBuilder parts = new MultipartBodyBuilder();
        parts.part(FILE_PART, new NamedResource(fileName, content));
        return store.post(StoredFile.class, "/files",
                MediaType.MULTIPART_FORM_DATA, parts.build());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Download download(@NonNull UUID id) {
        return store.call(store.client().get().uri("/files/{id}", id),
                (request, response) -> {
                    String name = response.getHeaders().getContentDisposition()
                            .getFilename();
                    return new Download(name == null ? DEFAULT_NAME : name,
                            response.getBody().readAllBytes());
                });
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void delete(@NonNull UUID id) {
        store.delete("/files/{id}", id);
    }

    /**
     * Содержимое файла с именем: без имени multipart-часть не считается
     * файлом.
     */
    private static final class NamedResource extends ByteArrayResource {

        /** Имя файла в части формы. */
        private final String fileName;

        /**
         * Создаёт ресурс.
         *
         * @param fileName имя файла
         * @param content  содержимое
         */
        NamedResource(String fileName, byte[] content) {
            super(content);
            this.fileName = fileName;
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public String getFilename() {
            return fileName;
        }
    }
}
