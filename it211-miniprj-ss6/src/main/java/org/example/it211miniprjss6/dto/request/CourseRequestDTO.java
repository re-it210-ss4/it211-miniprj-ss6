package org.example.it211miniprjss6.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class CourseRequestDTO {
    @NotBlank
    private String name;
    private String description;
    @Positive
    private Double price;
}