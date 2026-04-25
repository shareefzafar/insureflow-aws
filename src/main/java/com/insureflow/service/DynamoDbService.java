package com.insureflow.service;

import com.insureflow.model.ClaimRecord;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;

import java.util.logging.Logger;

@Service
public class DynamoDbService {

    private static final Logger log =
            Logger.getLogger(DynamoDbService.class.getName());

    private final DynamoDbTable<ClaimRecord> claimTable;

    public DynamoDbService(
            DynamoDbTable<ClaimRecord> claimTable) {
        this.claimTable = claimTable;
    }

    public void saveClaim(ClaimRecord record) {
        claimTable.putItem(record);
        log.info("Saved claim to DynamoDB: "
                + record.getClaimId());
    }

    public ClaimRecord getClaim(String claimId,
                                String submittedAt) {
        return claimTable.getItem(
                Key.builder()
                        .partitionValue(claimId)
                        .sortValue(submittedAt)
                        .build()
        );
    }

    public void updateStatus(String claimId,
                             String submittedAt,
                             String newStatus) {
        ClaimRecord record = getClaim(claimId, submittedAt);
        if (record != null) {
            record.setStatus(newStatus);
            claimTable.updateItem(record);
            log.info("Updated claim status: "
                    + claimId + " -> " + newStatus);
        }
    }
}