package com.insureflow.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClaimEvent {
    private String claimId;
    private String fileName;
    private String s3Key;
    private String status;
    private String submittedAt;
    private String contentType;
    private long   fileSizeBytes;
}