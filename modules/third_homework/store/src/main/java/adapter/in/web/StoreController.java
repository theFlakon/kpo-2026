package adapter.in.web;

import application.ArtifactContent;
import application.StorageService;
import domain.artifact.Artifact;
import domain.exception.StorageFailedException;
import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * REST API хранилища: загрузка, карточка, скачивание и удаление файла.
 *
 * <p>Метод контроллера — тонкая прослойка: достать данные из запроса,
 * вызвать сценарий, собрать ответ. Правил здесь нет.
 */
@RestController
@RequestMapping("/files")
@RequiredArgsConstructor
public final class StoreController {

    /** Сценарии хранения. */
    @NonNull
    private final StorageService storage;

    /**
     * Сохраняет загруженный файл.
     *
     * @param file файл из поля формы {@code file}
     * @return 201 и карточка файла
     */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ArtifactResponse> upload(
            @RequestParam("file") MultipartFile file) {
        Artifact artifact = storage.store(file.getOriginalFilename(),
                bytesOf(file));
        return ResponseEntity
                .created(URI.create("/files/" + artifact.id().value()))
                .body(ArtifactResponse.of(artifact));
    }

    /**
     * Возвращает карточку файла.
     *
     * @param id идентификатор файла
     * @return карточка файла
     */
    @GetMapping("/{id}/meta")
    public ArtifactResponse meta(@PathVariable("id") UUID id) {
        return ArtifactResponse.of(storage.artifact(id));
    }

    /**
     * Отдаёт содержимое файла.
     *
     * @param id идентификатор файла
     * @return байты файла; имя — в заголовке {@code Content-Disposition}
     */
    @GetMapping("/{id}")
    public ResponseEntity<byte[]> download(@PathVariable("id") UUID id) {
        ArtifactContent file = storage.download(id);
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(file.artifact().fileName(), StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        disposition.toString())
                .body(file.content());
    }

    /**
     * Удаляет файл.
     *
     * @param id идентификатор файла
     * @return 204 без тела
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") UUID id) {
        storage.delete(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Читает содержимое загруженного файла.
     *
     * @param file загруженный файл
     * @return байты файла
     */
    private static byte[] bytesOf(MultipartFile file) {
        try {
            return file.getBytes();
        } catch (IOException e) {
            throw new StorageFailedException("прочитать загруженный файл", e);
        }
    }
}
