package com.example.constructioncompany.service;

import com.example.constructioncompany.api.user.UserMapper;
import com.example.constructioncompany.api.user.UserRq;
import com.example.constructioncompany.api.user.UserRs;
import com.example.constructioncompany.entity.UserEntity;
import com.example.constructioncompany.entity.UserRole;
import com.example.constructioncompany.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class UserService {

  private final UserRepository userRepository;
  private final UserMapper userMapper;

  @Transactional
  public UserRs registerCustomer(UserRq rq) {
    UserEntity entity = userMapper.RqToEntity(rq);
    entity.setUserRole(UserRole.CUSTOMER);
    userRepository.save(entity);
    return userMapper.EntityToRs(entity);
  }

  @Transactional
  public UserRs create(UserRq rq) {
    UserEntity entity = userMapper.RqToEntity(rq);
    userRepository.save(entity);
    return userMapper.EntityToRs(entity);
  }

  public UserRs getById(Long id) {
    UserEntity entity =
        userRepository
            .findById(id)
            .orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found: " + id));
    return userMapper.EntityToRs(entity);
  }

  public Page<UserRs> getCustomers(Pageable pageable) {
    return userRepository.findByUserRole(UserRole.CUSTOMER, pageable).map(userMapper::EntityToRs);
  }

  @Transactional
  public UserRs update(Long id, UserRq rq) {
    UserEntity entity =
        userRepository
            .findById(id)
            .orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found: " + id));
    userMapper.UpdateRqToEntity(rq, entity);
    userRepository.save(entity);
    return userMapper.EntityToRs(entity);
  }

  @Transactional
  public void delete(Long id) {
    if (!userRepository.existsById(id)) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found: " + id);
    }
    userRepository.deleteById(id);
  }
}
