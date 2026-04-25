package com.insureflow.controller;

import com.insureflow.service.SecretsManagerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/secrets")
@RequiredArgsConstructor
public class SecretsController {

    private final SecretsManagerService secretsService;

    // Fetch all keys from a secret (values masked)
    @GetMapping("/{secretName}")
    public ResponseEntity<Map<String, String>> getSecret(
            @PathVariable String secretName) {

        Map<String, String> secrets =
                secretsService.getSecret(
                        secretName.replace("-", "/"));

        // Mask values for security — never expose real values via API
        secrets.replaceAll((k, v) ->
                v.substring(0, 2) + "****"
                        + v.substring(v.length() - 2));

        return ResponseEntity.ok(secrets);
    }

    // Fetch a specific key from a secret
    @GetMapping("/{secretName}/{key}")
    public ResponseEntity<Map<String, String>> getSecretKey(
            @PathVariable String secretName,
            @PathVariable String key) {

        String value = secretsService.getSecretValue(
                secretName.replace("-", "/"), key);

        // Always mask the actual value
        String masked = value != null
                ? value.substring(0, 2) + "****"
                  + value.substring(value.length() - 2)
                : "NOT_FOUND";

        return ResponseEntity.ok(Map.of(
                "secretName", secretName,
                "key",        key,
                "value",      masked,
                "note",       "Value masked for security"
        ));
    }

    // Health check for secrets
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        try {
            // Try fetching the secret to verify connectivity
            secretsService.getSecret("insureflow/dev/config");
            return ResponseEntity.ok(Map.of(
                    "status",  "UP",
                    "service", "Secrets Manager",
                    "secret",  "insureflow/dev/config reachable"
            ));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of(
                    "status",  "DOWN",
                    "error",   e.getMessage()
            ));
        }
    }
}