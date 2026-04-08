package com.example.Specialist.service;
import com.example.Specialist.dto.ClientReviewDto;
import com.example.Specialist.entity.ClientReview;
import com.example.Specialist.entity.Services;
import com.example.Specialist.exception.ErrorCodes;
import com.example.Specialist.exception.ResourceNotFoundException;
import com.example.Specialist.exception.ResourceRelatedException;
import com.example.Specialist.mapper.ClientReviewMapper;
import com.example.Specialist.repository.ClientReviewRepository;
import com.example.Specialist.service.common.CloudinaryService;
import com.example.Specialist.service.common.FileUploadService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.net.URI;
import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ClientReviewService {

    private final ClientReviewRepository clientReviewRepository;
    private final ClientReviewMapper clientReviewMapper;

    private  final CloudinaryService cloudinaryService;

    @Transactional(readOnly = true)
    public ResponseEntity<?> getAll() {
        // List<BlogDto> blogDtoList = blogMapper.toDto(blogRepository.findAll());
        List<ClientReview> clientReviews = clientReviewRepository.findAll();
        List<ClientReviewDto> clientReviewDtoList = clientReviews.stream()
                .map(clientReview -> {
                    ClientReviewDto dto = clientReviewMapper.toDto(clientReview);

                    return dto;
                })
                .collect(Collectors.toList());
        return ResponseEntity.ok(clientReviewDtoList);
    }

    @Transactional(readOnly = true)
    public ResponseEntity<?> getById(Long id) {
        ClientReview clientReview = clientReviewRepository.findById(id).
                orElseThrow(() -> new ResourceNotFoundException(Services.class.getSimpleName(), id));
        ClientReviewDto clientReviewDto = clientReviewMapper.toDto(clientReview);

        return ResponseEntity.ok(clientReviewDto);
    }

    @Transactional
    public ResponseEntity<?> save(ClientReviewDto dto) {

        ClientReview clientReview = clientReviewMapper.toEntity(dto);
        clientReviewRepository.save(clientReview);
        ClientReviewDto clientReviewDto = clientReviewMapper.toDto(clientReview);
        return ResponseEntity.created(URI.create("/client-review/" + clientReview.getId())).body(clientReviewDto);
    }

    @Transactional
    public ResponseEntity<?> update(ClientReviewDto clientReviewDto, Long id) {
        ClientReview clientReview = clientReviewRepository.findById(id).
                orElseThrow(() -> new ResourceNotFoundException(Services.class.getSimpleName(), id));


        if (clientReviewDto.getVideo() != null && !clientReviewDto.getVideo().equals(clientReviewDto.getVideo())) {
            if (clientReview.getVideo() != null) {
                cloudinaryService.deleteFileByUrl(clientReview.getVideo());
            }
            clientReview.setVideo(clientReviewDto.getVideo());
        }

        clientReviewMapper.updateEntityFromDto(clientReviewDto, clientReview);
        clientReviewRepository.save(clientReview);
        return ResponseEntity.ok().build();
    }

    @Transactional
    public ResponseEntity<?> delete(Long id) {
        ClientReview clientReview = clientReviewRepository.findById(id).
                orElseThrow(() -> new ResourceNotFoundException(Services.class.getSimpleName(), id));
        try {
            if (clientReview.getVideo() != null) {
                cloudinaryService.deleteFileByUrl(clientReview.getVideo());
            }
            clientReviewRepository.delete(clientReview);
        } catch (Exception exception) {
            throw new ResourceRelatedException(Services.class.getSimpleName(), "id", id.toString(), ErrorCodes.RELATED_RESOURCE);
        }
        return ResponseEntity.noContent().build();
    }
}
