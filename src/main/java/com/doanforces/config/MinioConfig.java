//package com.doanforces.config;
//
//import io.minio.MinioClient;
//import lombok.Getter;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//
//import java.time.Duration;
//import java.time.temporal.ChronoUnit;
//
//@Configuration
//@Getter
//public class MinioConfig {
//    @Value("${minio.url}")
//    private String url;
//
//    @Value("${minio.access-key}")
//    private String accessKey;
//
//    @Value("${minio.secret-key}")
//    private String secretKey;
//
//    @Value("${minio.bucket}")
//    private String bucket;
//
//    private final int getDuration = Math.toIntExact(Duration.of(5, ChronoUnit.MINUTES).toSeconds());
//    private final int putDuration = Math.toIntExact(Duration.of(2, ChronoUnit.MINUTES).toSeconds());
//
//    @Bean
//    public MinioClient minioClient() {
//
//        return MinioClient.builder()
//                .endpoint(url)
//                .credentials(accessKey, secretKey)
//                .build();
//    }
//}
