package com.example.Specialist.service;

import com.example.Specialist.dto.BlogDto;
import com.example.Specialist.entity.Blog;
import com.example.Specialist.entity.Services;
import com.example.Specialist.exception.ErrorCodes;
import com.example.Specialist.exception.ResourceNotFoundException;
import com.example.Specialist.exception.ResourceRelatedException;
import com.example.Specialist.mapper.BlogMapper;
import com.example.Specialist.repository.BlogRepository;
import com.example.Specialist.service.common.CloudinaryService;
import com.example.Specialist.service.common.FileUploadService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BlogService {

    private final BlogRepository blogRepository;
    private final BlogMapper blogMapper;

    private  final CloudinaryService cloudinaryService;

    @Transactional(readOnly = true)
    public ResponseEntity<?> getAll() {
       // List<BlogDto> blogDtoList = blogMapper.toDto(blogRepository.findAll());
        List<Blog> blogs = blogRepository.findAll();
        List<BlogDto> blogDtoList = blogs.stream()
                .map(blog -> {
                    BlogDto dto = blogMapper.toDto(blog);
//                    if (blog.getPicture() != null) {
//                        String presignedUrl = fileUploadService.generatePresignedGetUrl(blog.getPicture(), Duration.ofHours(1));
//                        dto.setPicture(presignedUrl);  // ← رابط مؤقت للعرض
//                    }
////                    if (blog.getPicture() != null && !blog.getPicture().isBlank()) {
////                        dto.setPicture(blog.getPicture());   // fileKey فقط
////                    }
                    return dto;
                })
                .collect(Collectors.toList());
        return ResponseEntity.ok(blogDtoList);

    }

    @Transactional(readOnly = true)
    public ResponseEntity<?> getById(Long id) {
        Blog blog = blogRepository.findById(id).
                orElseThrow(() -> new ResourceNotFoundException(Services.class.getSimpleName(), id));
        BlogDto blogDto = blogMapper.toDto(blog);

        return ResponseEntity.ok(blogDto);

    }

    @Transactional
    public ResponseEntity<?> save(BlogDto dto) {

        Blog blog = blogMapper.toEntity(dto);
        blogRepository.save(blog);
        BlogDto blogDto = blogMapper.toDto(blog);
        return ResponseEntity.created(URI.create("/blog/" + blog.getId())).body(blogDto);
    }

    @Transactional
    public ResponseEntity<BlogDto> update(BlogDto blogDto, Long id) {
        Blog blog = blogRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Blog", id));
        // 1. التعامل مع الصورة أولاً (قبل الـ mapping)
        if (blogDto.getPicture() != null &&
                !Objects.equals(blogDto.getPicture(), blog.getPicture())) {

            // حذف الصورة القديمة
            if (blog.getPicture() != null && !blog.getPicture().isBlank()) {
                cloudinaryService.deleteFileByUrl(blog.getPicture());
            }

            // تعيين الصورة الجديدة
            blog.setPicture(blogDto.getPicture());
        }

        // 2. تحديث باقي الحقول باستخدام الـ Mapper (بعد ما حددنا الصورة)
        blogMapper.updateEntityFromDto(blogDto, blog);

        // 3. حفظ التغييرات
        Blog savedBlog = blogRepository.save(blog);

        // 4. تحويل للـ Response
        BlogDto responseDto = blogMapper.toDto(savedBlog);


        return ResponseEntity.ok(responseDto);
    }

    @Transactional
    public ResponseEntity<?> delete(Long id) {
        Blog blog = blogRepository.findById(id).
                orElseThrow(() -> new ResourceNotFoundException(Services.class.getSimpleName(), id));
        try {
            if (blog.getPicture() != null) {
              cloudinaryService.deleteFileByUrl(blog.getPicture());
            }

            blogRepository.delete(blog);
        } catch (Exception exception) {
            throw new ResourceRelatedException(Services.class.getSimpleName(), "id", id.toString(), ErrorCodes.RELATED_RESOURCE);
        }
        return ResponseEntity.noContent().build();
    }




}
