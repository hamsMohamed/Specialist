package com.example.Specialist.service.common;

import lombok.RequiredArgsConstructor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3AsyncClient;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.PresignedGetObjectRequest;
import software.amazon.awssdk.transfer.s3.S3TransferManager;
import software.amazon.awssdk.transfer.s3.model.UploadFileRequest;
import software.amazon.awssdk.transfer.s3.model.FileUpload;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;

import java.nio.file.Path;
import java.time.Duration;
import java.util.UUID;

;

@Service
@RequiredArgsConstructor
@Slf4j
public class FileUploadService {

    private final S3TransferManager transferManager;
    private final S3AsyncClient s3AsyncClient;  // ← أضفناه عشان الـ delete

   // @Value("${cloudflare.r2.bucket}")
    @Value("${backblaze.b2.bucket}")
    private String bucketName;
    @Value("${backblaze.b2.access-key}")
    private String accessKey;

    @Value("${backblaze.b2.secret-key}")
    private String secretKey;

    @Value("${backblaze.b2.endpoint}")
    private String endpoint;

    public String uploadFile(MultipartFile file, String folderPath) throws IOException {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("الملف فارغ");
        }
//        if (bucketName == null || bucketName.isBlank() || "YOUR_BUCKET".equals(bucketName)) {
//            String fakeUrl = "https://mock-storage.com/" + folderPath + "/" + UUID.randomUUID() + "-" + file.getOriginalFilename();
//            log.warn("R2 not configured - using mock URL: {}", fakeUrl);
//            return fakeUrl;
//        }


         ////            الجزء ده اللي بيستخدم في حاله لو كان الفرونت اللي بيقدر يوصل blazebucket ويرفع الصوره

//        if (bucketName == null || bucketName.isBlank() || bucketName.contains("YOUR") || bucketName.equals("specialist-coaching")) {
//            String fakeUrl = "https://mock-backblaze.com/" + bucketName + "/" + folderPath + "/" + UUID.randomUUID() + "-" + file.getOriginalFilename();
//            log.warn("B2 not fully configured - using mock URL: {}", fakeUrl);
//            return fakeUrl;
//        }
//        // 1. إنشاء اسم ملف فريد داخل الـ bucket
//       String originalFilename = file.getOriginalFilename();
//        String extension = originalFilename != null ? originalFilename.substring(originalFilename.lastIndexOf(".")) : "";
//        String fileKey = folderPath + "/" + UUID.randomUUID() + extension;
//


// استخراج الامتداد بطريقة آمنة
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }

        // إنشاء fileKey نظيف
        String fileKey = folderPath + "/" + UUID.randomUUID() + extension;

        // التحقق من الـ Bucket Configuration
        // لو الـ Bucket لسه مش configured كويس، نرجع الـ fileKey بس (مش رابط mock)
        if (bucketName == null || bucketName.isBlank() ||
                bucketName.contains("YOUR") || bucketName.equals("specialist-coaching")) {

            log.warn("B2 not fully configured - returning fileKey only: {}", fileKey);
            return fileKey;   // نرجع fileKey فقط
        }







//

        // 2. نقل الملف لملف مؤقت على السيرفر (لأن MultipartFile مش path مباشر)
        Path tempFile = Files.createTempFile("upload-", extension);
        file.transferTo(tempFile.toFile());

        try {
            // 3. بناء طلب الرفع
            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(fileKey)
                    .contentType(file.getContentType())
                    .build();

            // 4. رفع الملف باستخدام TransferManager (async تحت الغطاء)
            FileUpload upload = transferManager.uploadFile(UploadFileRequest.builder()
                    .source(tempFile)
                    .putObjectRequest(putObjectRequest)
                    .build());

            // 5. انتظر اكتمال الرفع (blocking call – آمن هنا)
            upload.completionFuture().join();

            log.info("تم رفع الملف بنجاح: {}", fileKey);

            // 6. بناء الـ public URL (R2 public URL)
           // return String.format("https://%s.r2.cloudflarestorage.com/%s", bucketName, fileKey);
            return String.format("https://f005.backblazeb2.com/file/%s/%s",bucketName,fileKey);

        } catch (Exception e) {
            log.error("فشل رفع الملف: {}", fileKey, e);
            throw new RuntimeException("فشل رفع الملف: " + e.getMessage(), e);
        } finally {
            // 7. حذف الملف المؤقت مهما حصل
            Files.deleteIfExists(tempFile);
        }
    }

    public String generatePresignedGetUrl(String fileKey, Duration duration) {
        if (fileKey == null || fileKey.isBlank()) {
            return null;
        }

        GetObjectRequest getRequest = GetObjectRequest.builder()
                .bucket(bucketName)
                .key(fileKey)
                .build();

        try {
            PresignedGetObjectRequest presigned = S3Presigner.builder()
                    .credentialsProvider(StaticCredentialsProvider.create(
                            AwsBasicCredentials.create(accessKey, secretKey)))
                    .endpointOverride(URI.create(endpoint))
                    .region(Region.of("us-east-005"))  // غيّري حسب منطقتك
                    .build()
                    .presignGetObject(r -> r
                            .signatureDuration(duration)  // مثلاً ساعة
                            .getObjectRequest(getRequest));

            String presignedUrl = presigned.url().toString();
            log.info("Generated presigned GET URL for key: {}", fileKey);
            return presignedUrl;

        } catch (Exception e) {
            log.error("Failed to generate presigned GET URL for key: {}", fileKey, e);
            return null;
        }
    }


//    public void deleteFile(String fileUrl) {
//        if (fileUrl == null || !fileUrl.contains(bucketName)) {
//            return;
//        }
//
//        // استخراج الـ key من الـ URL
//        String key = fileUrl.substring(fileUrl.indexOf(bucketName) + bucketName.length() + 1);
//
//        try {
//            DeleteObjectRequest deleteRequest = DeleteObjectRequest.builder()
//                    .bucket(bucketName)
//                    .key(key)
//                    .build();
//
//            // استخدام S3AsyncClient للحذف (async)
//            s3AsyncClient.deleteObject(deleteRequest).join();
//
//            log.info("تم حذف الملف: {}", key);
//        } catch (Exception e) {
//            log.error("فشل حذف الملف: {}", key, e);
//        }
//    }

    public void deleteFile(String fileKey) {
        if (fileKey == null || fileKey.isBlank()) {
            return;
        }

        try {
            DeleteObjectRequest deleteRequest = DeleteObjectRequest.builder()
                    .bucket(bucketName)
                    .key(fileKey)
                    .build();

            s3AsyncClient.deleteObject(deleteRequest).join();

            log.info("تم حذف الملف: {}", fileKey);
        } catch (Exception e) {
            log.error("فشل حذف الملف: {}", fileKey, e);
        }
    }
}
