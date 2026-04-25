package com.insureflow.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSortKey;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@DynamoDbBean
public class ClaimRecord {

    private String claimId;
    private String submittedAt;
    private String fileName;
    private String s3Key;
    private String status;
    private String contentType;
    private long   fileSizeBytes;

    @DynamoDbPartitionKey
    public String getClaimId() {
        return claimId;
    }

    @DynamoDbSortKey
    public String getSubmittedAt() {
        return submittedAt;
    }
}