package adapter.in.web;

import application.Download;
import application.InvalidSubmissionException;
import application.Report;
import application.SubmissionService;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * Публичный API сдачи: принять работу и скачать сданный файл.
 */
@RestController
@RequiredArgsConstructor
public final class SubmissionController {

    /** Сценарии сдачи. */
    @NonNull
    private final SubmissionService submissions;

    /**
     * Принимает работу: сохраняет файл в Store и проверяет в Analysis.
     *
     * @param student      имя студента
     * @param assignmentId обозначение задания
     * @param file         файл с исходниками
     * @return 201 и отчёт о сборке
     */
    @PostMapping(path = "/submissions",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Report> submit(
            @RequestParam("student") String student,
            @RequestParam("assignmentId") String assignmentId,
            @RequestParam("file") MultipartFile file) {
        Report report = submissions.submit(student, assignmentId,
                file.getOriginalFilename(), bytesOf(file));
        return ResponseEntity.created(URI.create("/reports/" + report.id()))
                .body(report);
    }

    /**
     * Отдаёт сданный файл.
     *
     * @param id идентификатор файла
     * @return байты файла
     */
    @GetMapping("/artifacts/{id}")
    public ResponseEntity<byte[]> artifact(@PathVariable("id") UUID id) {
        Download file = submissions.file(id);
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(file.fileName(), StandardCharsets.UTF_8).build();
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        disposition.toString())
                .body(file.content());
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
            throw new InvalidSubmissionException(
                    "Не удалось прочитать загруженный файл");
        }
    }
}
