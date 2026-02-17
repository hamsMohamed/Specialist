package com.example.Specialist.service.common;

import lombok.RequiredArgsConstructor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.services.s3.S3AsyncClient;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.transfer.s3.S3TransferManager;
import software.amazon.awssdk.transfer.s3.model.UploadFileRequest;
import software.amazon.awssdk.transfer.s3.model.FileUpload;
import java.io.IOException;
import java.nio.file.Files;

import java.nio.file.Path;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class FileUploadService {

    private final S3TransferManager transferManager;
    private final S3AsyncClient s3AsyncClient;  // ← أضفناه عشان الـ delete

    @Value("${cloudflare.r2.bucket}")
    private String bucketName;

    public String uploadFile(MultipartFile file, String folderPath) throws IOException {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("الملف فارغ");
        }

        // 1. إنشاء اسم ملف فريد داخل الـ bucket
        String originalFilename = file.getOriginalFilename();
        String extension = originalFilename != null ? originalFilename.substring(originalFilename.lastIndexOf(".")) : "";
        String fileKey = folderPath + "/" + UUID.randomUUID() + extension;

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
            return String.format("https://%s.r2.cloudflarestorage.com/%s", bucketName, fileKey);

        } catch (Exception e) {
            log.error("فشل رفع الملف: {}", fileKey, e);
            throw new RuntimeException("فشل رفع الملف: " + e.getMessage(), e);
        } finally {
            // 7. حذف الملف المؤقت مهما حصل
            Files.deleteIfExists(tempFile);
        }
    }

    /**
     * حذف ملف موجود في R2 بناءً على الـ URL
     * @param fileUrl الرابط العام للملف (اللي رجعناه من uploadFile)
     */
    public void deleteFile(String fileUrl) {
        if (fileUrl == null || !fileUrl.contains(bucketName)) {
            return;
        }

        // استخراج الـ key من الـ URL
        String key = fileUrl.substring(fileUrl.indexOf(bucketName) + bucketName.length() + 1);

        try {
            DeleteObjectRequest deleteRequest = DeleteObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .build();

            // استخدام S3AsyncClient للحذف (async)
            s3AsyncClient.deleteObject(deleteRequest).join();

            log.info("تم حذف الملف: {}", key);
        } catch (Exception e) {
            log.error("فشل حذف الملف: {}", key, e);
        }
    }
}
