package com.example.constructioncompany.api.user;

import com.example.constructioncompany.entity.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserRq(
    @NotBlank @Size(max = 50) String firstName,
    @NotBlank @Size(max = 50) String lastName,
    @NotBlank @Email @Size(max = 50) String email,
    @NotBlank @Size(min = 6, max = 255) String password,
    UserRole userRole) {}
