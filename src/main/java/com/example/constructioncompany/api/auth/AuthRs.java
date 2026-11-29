package com.example.constructioncompany.api.auth;

import com.example.constructioncompany.api.user.UserRs;

public record AuthRs(
        String token,
        UserRs user
) { }