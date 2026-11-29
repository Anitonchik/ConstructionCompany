package com.example.constructioncompany.api.user;

import com.example.constructioncompany.entity.UserRole;

public record UserRs(Long id, String firstName, String lastName, String email, UserRole userRole) {}
