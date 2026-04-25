package com.insureflow.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.secretsmanager.SecretsManagerClient;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueRequest;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueResponse;

import java.util.Map;
import java.util.logging.Logger;

@Service
public class SecretsManagerService {

    private static final Logger log =
            Logger.getLogger(SecretsManagerService.class.getName());

    private final SecretsManagerClient secretsClient;
    private final ObjectMapper objectMapper;

    @Value("${aws.region:ap-southeast-2}")
    private String region;

    public SecretsManagerService(
            @Value("${aws.region:ap-southeast-2}") String region) {
        this.secretsClient = SecretsManagerClient.builder()
                .region(Region.of(region))
                .credentialsProvider(
                        DefaultCredentialsProvider.create())
                .build();
        this.objectMapper = new ObjectMapper();
    }

    // Fetch entire secret as a Map
    @SuppressWarnings("unchecked")
    public Map<String, String> getSecret(String secretName) {
        try {
            GetSecretValueResponse response =
                    secretsClient.getSecretValue(
                            GetSecretValueRequest.builder()
                                    .secretId(secretName)
                                    .build()
                    );

            String secretString = response.secretString();
            log.info("Secret fetched: " + secretName);

            return objectMapper.readValue(
                    secretString, Map.class);

        } catch (Exception e) {
            log.severe("Failed to fetch secret: "
                    + secretName + " -> " + e.getMessage());
            throw new RuntimeException(
                    "Could not fetch secret: " + secretName, e);
        }
    }

    // Fetch a single key from a secret
    public String getSecretValue(String secretName,
                                 String key) {
        Map<String, String> secrets = getSecret(secretName);
        String value = secrets.get(key);
        if (value == null) {
            log.warning("Key not found in secret: " + key);
        }
        return value;
    }
}