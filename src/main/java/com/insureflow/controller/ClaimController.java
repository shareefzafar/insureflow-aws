package com.insureflow.controller;

import com.insureflow.model.ClaimEvent;
import com.insureflow.model.ClaimRecord;
import com.insureflow.service.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.Part;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Logger;

@RestController
@RequestMapping("/api/claims")
@RequiredArgsConstructor
public class ClaimController {

    private static final Logger log =
            Logger.getLogger(ClaimController.class.getName());

    private final S3Service           s3Service;
    private final SqsService          sqsService;
    private final DynamoDbService     dynamoDbService;
    private final SnsService          snsService;
    private final CloudWatchService   cloudWatchService;

    @PostMapping("/submit")
    public ResponseEntity<?> submitClaim(
            HttpServletRequest request) {

        long startTime = System.currentTimeMillis();

        try {
            Part filePart  = request.getPart("file");
            Part claimPart = request.getPart("claimId");

            if (filePart == null) {
                cloudWatchService.recordClaimError(
                        "MissingFilePart");
                return ResponseEntity.badRequest()
                        .body("file part is missing");
            }

            String claimId = (claimPart != null)
                    ? new String(claimPart.getInputStream()
                                 .readAllBytes()).trim()
                    : "CLM-" + UUID.randomUUID().toString()
                               .substring(0, 8).toUpperCase();

            byte[] fileBytes   = filePart.getInputStream()
                    .readAllBytes();
            String fileName    = filePart
                    .getSubmittedFileName();
            String contentType = filePart.getContentType()
                    != null
                    ? filePart.getContentType()
                    : "application/octet-stream";
            String submittedAt = LocalDateTime.now()
                    .format(DateTimeFormatter
                            .ISO_LOCAL_DATE_TIME);

            // 1. Upload to S3
            String key = s3Service.uploadFile(
                    claimId, fileName,
                    fileBytes, contentType);

            // 2. Save to DynamoDB
            ClaimRecord record = ClaimRecord.builder()
                    .claimId(claimId)
                    .fileName(fileName)
                    .s3Key(key)
                    .status("SUBMITTED")
                    .contentType(contentType)
                    .fileSizeBytes(fileBytes.length)
                    .submittedAt(submittedAt)
                    .build();
            dynamoDbService.saveClaim(record);

            // 3. Send SQS event
            ClaimEvent event = ClaimEvent.builder()
                    .claimId(claimId)
                    .fileName(fileName)
                    .s3Key(key)
                    .status("SUBMITTED")
                    .contentType(contentType)
                    .fileSizeBytes(fileBytes.length)
                    .submittedAt(submittedAt)
                    .build();
            sqsService.sendClaimEvent(event);

            // 4. Send SNS notification
            snsService.notifyClaimSubmitted(
                    claimId, fileName, fileBytes.length);

            // 5. Record CloudWatch metrics ← NEW
            cloudWatchService.recordClaimSubmitted(claimId);
            cloudWatchService.recordUploadSize(
                    fileBytes.length);
            cloudWatchService.recordResponseTime(
                    System.currentTimeMillis() - startTime);

            log.info("Claim submitted: "
                    + claimId + " -> " + key);

            return ResponseEntity.ok(record);

        } catch (Exception e) {
            // Record error metric
            cloudWatchService.recordClaimError(
                    e.getClass().getSimpleName());
            e.printStackTrace();
            return ResponseEntity.status(500)
                    .body("Error: " + e.getMessage());
        }
    }

    @GetMapping("/{claimId}/status")
    public ResponseEntity<?> getStatus(
            @PathVariable String claimId,
            @RequestParam  String submittedAt) {

        ClaimRecord record = dynamoDbService
                .getClaim(claimId, submittedAt);

        if (record == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(record);
    }

    @GetMapping("/{claimId}/files")
    public ResponseEntity<Map<String, Object>> listFiles(
            @PathVariable String claimId) {

        List<String> files = s3Service.listFiles(claimId);
        return ResponseEntity.ok(Map.of(
                "claimId", claimId,
                "files",   files,
                "count",   files.size()
        ));
    }

    @GetMapping("/{claimId}/download-link")
    public ResponseEntity<Map<String, String>> downloadLink(
            @PathVariable String claimId,
            @RequestParam  String fileName) {

        String key = "claims/" + claimId + "/" + fileName;
        String url = s3Service
                .generatePresignedUrl(key).toString();

        return ResponseEntity.ok(Map.of(
                "claimId",     claimId,
                "fileName",    fileName,
                "downloadUrl", url,
                "expiresIn",   "15 minutes"
        ));
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of(
                "status",  "UP",
                "service", "InsureFlow Claims API",
                "phase",   "C - CloudWatch + X-Ray"
        ));
    }
}