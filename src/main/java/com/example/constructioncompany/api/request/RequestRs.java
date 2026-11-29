package com.example.constructioncompany.api.request;

import com.example.constructioncompany.api.service.ServiceRs;
import com.example.constructioncompany.entity.RequestStatus;
import java.time.LocalDateTime;
import java.util.List;

public record RequestRs(
    Long id,
    Long userId,
    String name,
    String description,
    LocalDateTime createdAt,
    String rejectionReason,
    RequestStatus requestStatus,
    List<ServiceRs> services) {}
