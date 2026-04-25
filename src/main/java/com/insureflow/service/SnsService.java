package com.insureflow.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sns.model.PublishRequest;
import software.amazon.awssdk.services.sns.model.PublishResponse;

import java.util.logging.Logger;

@Service
public class SnsService {

    private static final Logger log =
            Logger.getLogger(SnsService.class.getName());

    private final SnsClient snsClient;

    @Value("${aws.sns.topic-arn}")
    private String topicArn;

    public SnsService(SnsClient snsClient) {
        this.snsClient = snsClient;
    }

    // Send claim submitted notification
    public void notifyClaimSubmitted(String claimId,
                                     String fileName,
                                     long   fileSize) {
        String subject = "New Claim Submitted: " + claimId;
        String message = buildClaimSubmittedMessage(
                claimId, fileName, fileSize);

        publish(subject, message);
    }

    // Send fraud alert notification
    public void notifyFraudSuspected(String claimId,
                                     String status,
                                     String fraudScore) {
        String subject = "⚠️ FRAUD ALERT: " + claimId;
        String message = buildFraudAlertMessage(
                claimId, status, fraudScore);

        publish(subject, message);
    }

    // Generic publish
    public void publish(String subject, String message) {
        try {
            PublishResponse response = snsClient.publish(
                    PublishRequest.builder()
                            .topicArn(topicArn)
                            .subject(subject)
                            .message(message)
                            .build()
            );

            log.info("SNS notification sent. MessageId: "
                    + response.messageId());

        } catch (Exception e) {
            log.severe("Failed to send SNS notification: "
                    + e.getMessage());
        }
    }

    // ── Message Builders ──────────────────────────────────────────

    private String buildClaimSubmittedMessage(
            String claimId,
            String fileName,
            long   fileSize) {
        return """
            ═══════════════════════════════════
            INSUREFLOW — NEW CLAIM SUBMITTED
            ═══════════════════════════════════
                        
            Claim ID  : %s
            File Name : %s
            File Size : %d bytes
                        
            Status    : SUBMITTED
                        
            Action Required:
            Please review this claim in the
            InsureFlow system within 24 hours.
                        
            ═══════════════════════════════════
            InsureFlow Claims System
            ═══════════════════════════════════
            """.formatted(claimId, fileName, fileSize);
    }

    private String buildFraudAlertMessage(
            String claimId,
            String status,
            String fraudScore) {
        return """
            ═══════════════════════════════════
            ⚠️  INSUREFLOW — FRAUD ALERT
            ═══════════════════════════════════
                        
            Claim ID    : %s
            Status      : %s
            Fraud Score : %s
                        
            This claim has been flagged by our
            automated fraud detection system.
                        
            Action Required:
            URGENT - Please review immediately.
                        
            ═══════════════════════════════════
            InsureFlow Fraud Detection System
            ═══════════════════════════════════
            """.formatted(claimId, status, fraudScore);
    }
}