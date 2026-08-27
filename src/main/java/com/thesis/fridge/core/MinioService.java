package com.thesis.fridge.core;

import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.errors.ErrorResponseException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

@Component
@RequiredArgsConstructor
public class MinioService {
    @Value("${spring.application.s3_username}")
    private String accessKey;
    @Value("${spring.application.s3_password}")
    private String secretKey;


    public byte[] uploadFile(String fileName, byte[] fileContent, String bucketName) {
        try {
            MinioClient minioClient = MinioClient.builder()
                    .credentials(accessKey, secretKey)
                    .endpoint("http://127.0.0.1:9000")
                    .build();
            ByteArrayInputStream bais =  new ByteArrayInputStream(fileContent);
            minioClient.putObject(
                PutObjectArgs.builder()
                        .bucket(bucketName)
                        .object(fileName)
                        .stream(bais, fileContent.length, -1)
                        .contentType("image/jpeg")
                        .build()
            );
            return obtainFile(fileName, bucketName);
        } catch (Exception e) {
            throw  new ApiException(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    public byte[] obtainFile(String fileName, String bucketName) throws ErrorResponseException {
        try {
            MinioClient minioClient = MinioClient.builder()
                    .credentials("admin", "password123")
                    .endpoint("http://127.0.0.1:9000")
                    .build();

            InputStream inputStream = minioClient.getObject(
                    GetObjectArgs.builder()
                            .bucket(bucketName)
                            .object(fileName)
                            .build()
            );

            return inputStream.readAllBytes();
        } catch (ErrorResponseException errorResponseException) {
            throw errorResponseException;
        } catch (Exception e) {
            throw new ApiException(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    public void deleteFile(String fileName, String bucketName) {
        try {
            MinioClient minioClient = MinioClient.builder()
                    .credentials(accessKey, secretKey)
                    .endpoint("http://127.0.0.1:9000")
                    .build();

            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(bucketName)
                            .object(fileName)
                            .build()
            );
        } catch (Exception e) {
            throw  new ApiException(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
