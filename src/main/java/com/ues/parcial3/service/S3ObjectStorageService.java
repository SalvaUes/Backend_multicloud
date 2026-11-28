package com.ues.parcial3.service;

import com.ues.parcial3.config.AppProperties;
import java.io.InputStream;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

@Service
public class S3ObjectStorageService implements ObjectStorageService {

    private final S3Client s3Client;
    private final AppProperties properties;

    public S3ObjectStorageService(S3Client s3Client, AppProperties properties) {
        this.s3Client = s3Client;
        this.properties = properties;
    }

    @Override
    public void upload(String key, String mimeType, byte[] content) {
        s3Client.putObject(
                PutObjectRequest.builder()
                        .bucket(properties.s3().inputBucket())
                        .key(key)
                        .contentType(mimeType)
                        .build(),
                RequestBody.fromBytes(content));
    }

    @Override
    public InputStream download(String key) {
        ResponseInputStream<GetObjectResponse> response = s3Client.getObject(
                GetObjectRequest.builder()
                        .bucket(properties.s3().outputBucket())
                        .key(key)
                        .build());
        return response;
    }
}
