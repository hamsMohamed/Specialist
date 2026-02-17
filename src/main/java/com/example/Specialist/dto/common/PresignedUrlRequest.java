package com.example.Specialist.dto.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PresignedUrlRequest {

    @NotBlank(message = "file name is mandatory")
    private String fileName;

    @NotBlank(message = "content type is mandatory")
    private String contentType;
}
