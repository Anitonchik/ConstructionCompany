package com.example.constructioncompany.repository;

import com.example.constructioncompany.entity.RequestEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RequestRepository extends JpaRepository<RequestEntity, Long> {
  Page<RequestEntity> findByUser_Id(Long userId, Pageable pageable);
}
