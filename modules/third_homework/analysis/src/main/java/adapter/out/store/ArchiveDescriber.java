package adapter.out.store;

import domain.build.Project;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

/**
 * Превращает присланный файл в описание проекта.
 *
 * <p>Файл с расширением {@code .zip} разбирается как архив, любой другой —
 * считается одиночным файлом. Содержимое файлов не анализируется, нужны
 * только пути. Чтобы «бомба» (маленький архив, который распаковывается
 * в гигабайты) не повесила сервис, число файлов и суммарный распакованный
 * объём ограничены: превышение — архив «нечитаемый».
 */
@RequiredArgsConstructor
public final class ArchiveDescriber {

    /** Расширение архивов. */
    private static final String ZIP_SUFFIX = ".zip";

    /** Размер буфера чтения. */
    private static final int BUFFER_SIZE = 8192;

    /** Длина сигнатуры ZIP — первые байты «PK». */
    private static final int SIGNATURE_LENGTH = 2;

    /** Наибольшее число файлов в архиве. */
    private final int maxEntries;

    /** Наибольший суммарный объём распаковки в байтах. */
    private final long maxUnpackedBytes;

    /**
     * Описывает файл.
     *
     * @param fileName имя файла
     * @param content  содержимое, возможно пустое
     * @return проект; для повреждённого архива — с признаком
     *         {@code readable = false}
     */
    public Project describe(@NonNull String fileName,
                            @NonNull byte[] content) {
        if (!fileName.toLowerCase(Locale.ROOT).endsWith(ZIP_SUFFIX)) {
            return new Project(fileName, content.length, List.of(fileName),
                    true);
        }
        if (!hasZipSignature(content)) {
            return new Project(fileName, content.length, List.of(), false);
        }
        try {
            return new Project(fileName, content.length, entries(content),
                    true);
        } catch (IOException | IllegalArgumentException e) {
            return new Project(fileName, content.length, List.of(), false);
        }
    }

    /**
     * Читает пути файлов архива, соблюдая ограничения.
     *
     * <p>Кодировка имён — ISO-8859-1: она не отвергает никакие байты, а
     * правилам нужны только латинские расширения и имена сборочных файлов.
     *
     * @param content содержимое архива
     * @return пути файлов без каталогов
     * @throws IOException если архив повреждён или превышает ограничения
     */
    private List<String> entries(byte[] content) throws IOException {
        List<String> paths = new ArrayList<>();
        long unpacked = 0;
        byte[] buffer = new byte[BUFFER_SIZE];
        try (ZipInputStream zip = new ZipInputStream(
                new ByteArrayInputStream(content),
                StandardCharsets.ISO_8859_1)) {
            ZipEntry entry = zip.getNextEntry();
            while (entry != null) {
                if (paths.size() >= maxEntries) {
                    throw new IOException("Слишком много файлов в архиве");
                }
                if (!entry.isDirectory()) {
                    paths.add(entry.getName());
                }
                int read = zip.read(buffer);
                while (read > 0) {
                    unpacked += read;
                    if (unpacked > maxUnpackedBytes) {
                        throw new IOException("Архив слишком велик");
                    }
                    read = zip.read(buffer);
                }
                entry = zip.getNextEntry();
            }
        }
        return paths;
    }

    /**
     * Начинается ли содержимое с сигнатуры ZIP.
     *
     * @param content содержимое файла
     * @return {@code true}, если первые байты — «PK»
     */
    private static boolean hasZipSignature(byte[] content) {
        return content.length >= SIGNATURE_LENGTH && content[0] == 'P'
                && content[1] == 'K';
    }
}
