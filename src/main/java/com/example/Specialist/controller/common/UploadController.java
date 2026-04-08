package com.example.Specialist.controller.common;

import com.example.Specialist.service.common.CloudinaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/upload")
@CrossOrigin(origins = "*")   // غيرها لاحقًا حسب الـ frontend URL
@RequiredArgsConstructor
public class UploadController {

    private final CloudinaryService cloudinaryService;

    @PostMapping
    public ResponseEntity<Map<String, String>> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "folder") String folder) {

        try {
            String fileUrl = cloudinaryService.uploadFile(file, folder);

            return ResponseEntity.ok(Map.of(
                    "success", "true",
                    "url", fileUrl
            ));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (IOException e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "فشل في رفع الملف: " + e.getMessage()));
        }
    }
}
