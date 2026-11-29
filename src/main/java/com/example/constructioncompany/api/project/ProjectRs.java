package com.example.constructioncompany.api.project;

import com.example.constructioncompany.entity.ProjectStatus;
import java.time.LocalDateTime;

public record ProjectRs(
    Long id,
    Long requestId,
    String name,
    String description,
    ProjectStatus projectStatus,
    LocalDateTime startDate,
    LocalDateTime deadlineDate) {}
