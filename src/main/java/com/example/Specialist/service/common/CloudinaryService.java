package com.example.Specialist.service.common;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;


import java.io.IOException;
import java.util.Map;

@Slf4j
@Service
public class CloudinaryService {

    @Autowired
    private Cloudinary cloudinary;



    /**
     * رفع ملف عام (صورة - SVG - فيديو - أيقونة)
     */
    public String uploadFile(MultipartFile file, String folderName) throws IOException {

        if (file.isEmpty()) {
            throw new IllegalArgumentException("الملف فارغ!");
        }

        String fileName = file.getOriginalFilename() != null ?
                file.getOriginalFilename().toLowerCase() : "";

        // تحديد resource_type بشكل ذكي وبسيط
        String resourceType = "auto";

        if (fileName.endsWith(".svg")) {
            resourceType = "image";     // SVG أفضل يتعامل كـ image
        }
        else if (isVideoFile(fileName)) {
            resourceType = "video";
        }
        // else → auto (للصور العادية PNG, JPG, WebP ...)

        Map<String, Object> uploadParams = ObjectUtils.asMap(
                "folder", folderName,           // مثال: "coaching/backgrounds" أو "coaching/icons" أو "coaching/videos"
                "resource_type", resourceType,
                "overwrite", false,
                "unique_filename", true
        );

        Map uploadResult = cloudinary.uploader().upload(file.getBytes(), uploadParams);

        return (String) uploadResult.get("secure_url");
    }

    /**
     * دالة بسيطة للتحقق من الفيديو
     */
    private boolean isVideoFile(String fileName) {
        return fileName.endsWith(".mp4") ||
                fileName.endsWith(".mov") ||
                fileName.endsWith(".avi") ||
                fileName.endsWith(".webm") ||
                fileName.endsWith(".mkv");
    }

    // حذف ملف (اختياري)
    public void deleteFileByUrl(String imageUrl) {
        if (imageUrl == null || imageUrl.isBlank()) {
            return;
        }

        try {
            String publicId = extractPublicIdFromUrl(imageUrl);
            cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
            log.info("Image deleted successfully from Cloudinary: {}", publicId);
        } catch (Exception e) {
            // لو فشل الحذف، نكمل عادي ولا نوقف التحديث
            log.warn("Failed to delete old image from Cloudinary: {}", imageUrl, e);
        }
    }

    /**
     * استخراج public_id من Cloudinary URL
     */
    private String extractPublicIdFromUrl(String imageUrl) {
        try {
            // مثال: https://res.cloudinary.com/demo/image/upload/v1234567890/blogs/myimage.jpg
            // هنطلع: blogs/myimage
            String[] parts = imageUrl.split("/upload/");
            if (parts.length > 1) {
                String afterUpload = parts[1];
                // إزالة الـ version إن وجد (v1234567890/)
                afterUpload = afterUpload.replaceFirst("^v\\d+/", "");
                // إزالة الامتداد
                return afterUpload.replaceFirst("\\.[^.]+$", "");
            }
            return imageUrl; // fallback
        } catch (Exception e) {
            return imageUrl;
        }
    }
}
