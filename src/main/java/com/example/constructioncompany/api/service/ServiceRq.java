package com.example.constructioncompany.api.service;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ServiceRq(
    @NotBlank @Size(max = 255) String name,
    @Size(max = 1000) String description,
    @Min(0) Double price,
    @Min(0) Integer durationDays) {}
