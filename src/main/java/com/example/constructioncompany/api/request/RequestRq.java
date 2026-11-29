package com.example.constructioncompany.api.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record RequestRq(
    @NotNull Long userId,
    @NotBlank @Size(max = 255) String name,
    @Size(max = 1000) String description,
    List<Long> serviceIds) {}
