package com.example.constructioncompany.repository;

import com.example.constructioncompany.entity.UserEntity;
import com.example.constructioncompany.entity.UserRole;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<UserEntity, Long> {
  Page<UserEntity> findByUserRole(UserRole role, Pageable pageable);

  Optional<UserEntity> findByEmail(String email);
}
