package com.example.Specialist.service;

import com.example.Specialist.dto.BlogDto;
import com.example.Specialist.entity.Blog;
import com.example.Specialist.entity.Services;
import com.example.Specialist.exception.ErrorCodes;
import com.example.Specialist.exception.ResourceNotFoundException;
import com.example.Specialist.exception.ResourceRelatedException;
import com.example.Specialist.mapper.BlogMapper;
import com.example.Specialist.repository.BlogRepository;
import com.example.Specialist.service.common.FileUploadService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BlogService {

    private final BlogRepository blogRepository;
    private final BlogMapper blogMapper;
    private final FileUploadService fileUploadService;

    @Transactional(readOnly = true)
    public ResponseEntity<?> getAll() {

        List<BlogDto> blogDtoList = blogMapper.toDto(blogRepository.findAll());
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
    public ResponseEntity<?> update(BlogDto blogDto, Long id) {
        Blog blog = blogRepository.findById(id).
                orElseThrow(() -> new ResourceNotFoundException(Services.class.getSimpleName(), id));


        if (blogDto.getPicture() != null && !blogDto.getPicture().equals(blog.getPicture())) {
            if (blog.getPicture() != null) {
                fileUploadService.deleteFile(blog.getPicture());
            }
            blog.setPicture(blogDto.getPicture());
        }

        blogMapper.updateEntityFromDto(blogDto, blog);
        blogRepository.save(blog);
        return ResponseEntity.ok().build();
    }

    @Transactional
    public ResponseEntity<?> delete(Long id) {
        Blog blog = blogRepository.findById(id).
                orElseThrow(() -> new ResourceNotFoundException(Services.class.getSimpleName(), id));
        try {
            if (blog.getPicture() != null) {
                fileUploadService.deleteFile(blog.getPicture());
            }
            blogRepository.delete(blog);
        } catch (Exception exception) {
            throw new ResourceRelatedException(Services.class.getSimpleName(), "id", id.toString(), ErrorCodes.RELATED_RESOURCE);
        }
        return ResponseEntity.noContent().build();
    }




}
