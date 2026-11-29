package com.example.constructioncompany.api.service;

import java.time.LocalDateTime;

public record ServiceRs(
    Long id,
    String name,
    String description,
    Double price,
    Integer durationDays,
    LocalDateTime createdAt) {}
