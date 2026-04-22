package com.doanforces.common.util;

import com.doanforces.common.enums.LocalStorageErrorCode;
import com.doanforces.common.enums.SystemErrorCode;
import com.doanforces.common.exception.BusinessException;
import com.doanforces.common.exception.storage.LocalStorageException;
import com.doanforces.config.MinioConfig;
import io.minio.*;
import io.minio.http.Method;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

@Service
@Slf4j(topic = "STORAGE-SERVICE")
public class StorageService {

    private final MinioConfig config;

    private final MinioClient client;

    public StorageService(MinioClient minioClient, MinioConfig config) {
        this.client = minioClient;
        this.config = config;
    }

    public void deleteRecursive(Path dir) throws LocalStorageException {
        if (Files.exists(dir)) {

            try (var paths = Files.walk(dir)) {

                for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) {
                    Files.delete(path);
                }

            } catch (IOException e) {

                log.error("Delete failed: {}", e.getMessage());
                throw new LocalStorageException(LocalStorageErrorCode.DELETE_FAILED, e);
            }
        }
    }

    public void createDirectories(Path path) throws LocalStorageException {
        try {

            Files.createDirectories(path);
        } catch (IOException e) {
            log.error(e.getMessage());
            throw new LocalStorageException(LocalStorageErrorCode.CREATE_FAILED, e);
        }
    }

    private FileInputStream toStream(Path path) throws LocalStorageException {
        try {
            return new FileInputStream(path.toString());
        } catch (FileNotFoundException e) {
            throw new LocalStorageException(LocalStorageErrorCode.FILE_NOT_FOUND, e);
        }
    }

    public static record FileRecord(String filename, byte[] fileBytes) {}
    public ArrayList<FileRecord> unzip(Path path) throws LocalStorageException {

        ArrayList<FileRecord> fileRecords = new ArrayList<>();
        var inputStream = toStream(path);

        try (var zis = new ZipInputStream(inputStream)) {

            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                var fileName = entry.getName();
                if (entry.isDirectory() || (!fileName.endsWith(".in") && !fileName.endsWith(".out"))) continue;
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                zis.transferTo(outputStream);
                var fileBytes = outputStream.toByteArray();
                fileRecords.add(new FileRecord(fileName.split("/")[fileName.split("/").length - 1], fileBytes));
            }
        } catch (IOException e) {
            throw new LocalStorageException(LocalStorageErrorCode.UNZIP_FAILED, e);
        }
        return fileRecords;
    }

    public void save(String sourcePath, String filename, byte[] fileBytes) throws LocalStorageException{
        try {
            var path = Paths.get(sourcePath, filename);
            Files.write(path, fileBytes);
        } catch (IOException e) {
//            log.error(e.getMessage());
            throw new LocalStorageException(LocalStorageErrorCode.SAVE_FAILED, e);
        }
    }

//    public InputStream get() {
////        return Files.read
//    }

    public void put(String key, InputStream file, long size, String contentType) throws Exception {
        try {

            client.putObject(
                    PutObjectArgs.builder()
                            .contentType(contentType)
                            .bucket(config.getBucket())
                            .object(key)
                            .stream(file, size, 5 * 1024 * 1024)
                            .build()
            );
        } catch (Exception e) {

            log.error(e.getMessage());
            throw e;
        }
    }

    public InputStream get(String key) throws Exception {

        try {

            return client.getObject(
                    GetObjectArgs.builder()
                            .object(key)
                            .bucket(config.getBucket())
                            .build()
            );

        } catch (Exception e) {

            log.error(e.getMessage());
            throw new BusinessException(LocalStorageErrorCode.DOWNLOAD_FAILED);
        }

    }

    public void delete(String key) throws Exception {

        try {

             client.removeObject(
                    RemoveObjectArgs.builder()
                            .object(key)
                            .bucket(config.getBucket())
                            .build()
            );

        } catch (Exception e) {

            log.error(e.getMessage());
            throw new BusinessException(LocalStorageErrorCode.DELETE_FAILED);
        }

    }

    public String genPresignedUrl(String key, Method method) throws Exception {
        try {

            return client.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .expiry(Method.PUT == method ? config.getPutDuration() : config.getGetDuration())
                            .method(method)
                            .object(key)
                            .bucket(config.getBucket())
                            .build()
            );
        } catch (Exception e) {
            log.error(e.getMessage());
            throw new BusinessException(LocalStorageErrorCode.SIGN_URL_FAILED);
        }
    }
}
