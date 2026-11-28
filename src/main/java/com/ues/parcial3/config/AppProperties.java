package com.ues.parcial3.config;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record AppProperties(Aws aws, S3 s3, Cors cors) {

    public record Aws(String region) {
    }

    public record S3(String inputBucket, String outputBucket) {
    }

    public record Cors(List<String> allowedOrigins) {
    }
}
