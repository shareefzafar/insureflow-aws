package com.insureflow.service;

import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.cloudwatch.CloudWatchClient;
import software.amazon.awssdk.services.cloudwatch.model.*;

import java.time.Instant;
import java.util.logging.Logger;

@Service
public class CloudWatchService {

    private static final Logger log =
            Logger.getLogger(CloudWatchService.class.getName());

    private static final String NAMESPACE =
            "InsureFlow/Claims";

    private final CloudWatchClient cloudWatchClient;

    public CloudWatchService(
            CloudWatchClient cloudWatchClient) {
        this.cloudWatchClient = cloudWatchClient;
    }

    // Track claim submitted
    public void recordClaimSubmitted(String claimId) {
        putMetric("ClaimsSubmitted", 1.0,
                StandardUnit.COUNT);
        log.info("CloudWatch metric: ClaimsSubmitted +1"
                + " for " + claimId);
    }

    // Track claim errors
    public void recordClaimError(String errorType) {
        putMetric("ClaimErrors", 1.0,
                StandardUnit.COUNT);
        log.info("CloudWatch metric: ClaimError - "
                + errorType);
    }

    // Track S3 upload size
    public void recordUploadSize(long bytes) {
        putMetric("UploadSizeBytes",
                (double) bytes, StandardUnit.BYTES);
    }

    // Track fraud detected
    public void recordFraudDetected() {
        putMetric("FraudDetected", 1.0,
                StandardUnit.COUNT);
    }

    // Track response time
    public void recordResponseTime(long milliseconds) {
        putMetric("ResponseTimeMs",
                (double) milliseconds,
                StandardUnit.MILLISECONDS);
    }

    // Generic metric publisher
    private void putMetric(String metricName,
                           double value,
                           StandardUnit unit) {
        try {
            cloudWatchClient.putMetricData(
                    PutMetricDataRequest.builder()
                            .namespace(NAMESPACE)
                            .metricData(
                                    MetricDatum.builder()
                                            .metricName(metricName)
                                            .value(value)
                                            .unit(unit)
                                            .timestamp(Instant.now())
                                            .build()
                            )
                            .build()
            );
        } catch (Exception e) {
            log.warning("CloudWatch metric failed: "
                    + metricName + " -> " + e.getMessage());
        }
    }
}