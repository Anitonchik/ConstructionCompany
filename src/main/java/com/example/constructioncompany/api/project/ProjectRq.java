package com.example.constructioncompany.api.project;

import com.example.constructioncompany.entity.ProjectStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public record ProjectRq(
    Long requestId,
    @NotBlank @Size(max = 255) String name,
    @Size(max = 1000) String description,
    ProjectStatus projectStatus,
    LocalDateTime startDate,
    LocalDateTime deadlineDate) {}
