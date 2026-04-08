package com.example.Specialist.controller.common;

import com.example.Specialist.dto.common.PresignedUrlRequest;
import com.example.Specialist.dto.common.PresignedUrlResponse;
import com.example.Specialist.service.common.FileUploadService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3AsyncClient;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.PresignedPutObjectRequest;

import javax.validation.Valid;
import java.net.URI;
import java.time.Duration;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/upload")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Slf4j
public class UploadFile {

    private final S3AsyncClient s3AsyncClient;
   // @Value("${cloudflare.r2.bucket}")
    @Value("${backblaze.b2.bucket}")
    private String bucketName;

   // @Value("${cloudflare.r2.access-key}")
    @Value("${backblaze.b2.access-key}")
    private String accessKey;

   // @Value("${cloudflare.r2.secret-key}")
   @Value("${backblaze.b2.secret-key}")
    private String secretKey;

   // @Value("${cloudflare.r2.endpoint}")
   @Value("${backblaze.b2.endpoint}")
    private String endpoint;

   private final FileUploadService fileUploadService;

    private static final long MAX_FILE_SIZE_BYTES = 5L * 1024 * 1024 * 1024;
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "video/mp4", "video/webm", "video/quicktime", "video/x-msvideo",

            "image/jpeg", "image/png", "image/gif", "image/webp", "image/heic", "image/heif","image/svg+xml",

            "application/pdf"
            //  word أو txt بعدين: "application/msword", "text/plain"
    );
    @PostMapping("/presigned")
   // @PreAuthorize("isAuthenticated()")
    public ResponseEntity<PresignedUrlResponse> generatePresignedUrl(
            @Valid @RequestBody PresignedUrlRequest request) {

        // 1. Validation يدوية
        if (request.getFileName() == null || request.getFileName().isBlank()) {
            return badRequest("اسم الملف مطلوب");
        }

        String contentType = request.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType)) {
            return badRequest("نوع الملف غير مدعوم. المسموح: mp4, webm, mov, jpg, png, gif, webp, pdf ,svg");
        }

        // 2. بناء key فريد
        String originalFileName = request.getFileName();
        String extension = originalFileName.contains(".") ? originalFileName.substring(originalFileName.lastIndexOf(".")) : "";
        String fileKey = "uploads/" + UUID.randomUUID() + extension;  // folder عام "uploads" أو حسب احتياجك

        // 3. PutObjectRequest
        PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(fileKey)
                .contentType(contentType)
                .build();

        try {
            // 4. Presigned URL (30 دقيقة صلاحية)
            // 1. بناء S3Presigner بنفس إعدادات الـ R2
            S3Presigner presigner = S3Presigner.builder()
                    .credentialsProvider(StaticCredentialsProvider.create(
                            AwsBasicCredentials.create(accessKey, secretKey)))  // استخدمي credentials مباشرة من config
                    .endpointOverride(URI.create(endpoint))  // نفس endpoint اللي في R2Config
                    .region(Region.of("us-east-005"))  //"auto" for R2
                    .build();

            // 2. توليد الـ presigned URL
            PresignedPutObjectRequest presignedRequest = presigner.presignPutObject(r -> r
                    .signatureDuration(Duration.ofMinutes(30))
                    .putObjectRequest(putObjectRequest));

            String uploadUrl = presignedRequest.url().toString();

            log.info("Generated presigned URL for file: {} (key: {})", originalFileName, fileKey);

            return ResponseEntity.ok(new PresignedUrlResponse(uploadUrl, fileKey, null));

        } catch (Exception e) {
            log.error("Failed to generate presigned URL for file: {}", originalFileName, e);
            return ResponseEntity.status(500).body(new PresignedUrlResponse(null, null, "حدث خطأ أثناء توليد رابط الرفع"));
        }
    }

    private ResponseEntity<PresignedUrlResponse> badRequest(String message) {
        return ResponseEntity.badRequest().body(new PresignedUrlResponse(null, null, message));
    }

    //only for test code

    @GetMapping("/get-url/{fileKey}")
    public ResponseEntity<String> getPresignedUrl(@PathVariable String fileKey) {
        String url = fileUploadService.generatePresignedGetUrl(fileKey, Duration.ofHours(1));
        return url != null ? ResponseEntity.ok(url) : ResponseEntity.notFound().build();
    }

    /// ////////////////////////////////////////////////////////////////

    @PostMapping
    public ResponseEntity<?> uploadFileDirectly(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "folderPath", defaultValue = "uploads") String folderPath) {

        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "الملف فارغ"));
            }

            String fileKey = fileUploadService.uploadFile(file, folderPath);

            log.info("File uploaded successfully via backend: {}", fileKey);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "fileKey", fileKey
            ));

        } catch (Exception e) {
            log.error("Failed to upload file via backend", e);
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

}
