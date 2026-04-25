package com.insureflow.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.insureflow.model.ClaimEvent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;

import java.util.logging.Logger;

@Service
public class SqsService {

    private static final Logger log =
            Logger.getLogger(SqsService.class.getName());

    private final SqsClient sqsClient;
    private final ObjectMapper objectMapper;

    @Value("${aws.sqs.queue-url}")
    private String queueUrl;

    public SqsService(SqsClient sqsClient) {
        this.sqsClient    = sqsClient;
        this.objectMapper = new ObjectMapper();
    }

    public void sendClaimEvent(ClaimEvent event) {
        try {
            String message = objectMapper
                    .writeValueAsString(event);

            sqsClient.sendMessage(
                    SendMessageRequest.builder()
                            .queueUrl(queueUrl)
                            .messageBody(message)
                            .build()
            );

            log.info("SQS message sent for claim: "
                    + event.getClaimId());

        } catch (Exception e) {
            log.severe("Failed to send SQS message: "
                    + e.getMessage());
        }
    }
}