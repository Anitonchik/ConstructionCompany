package com.example.constructioncompany.unit.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.constructioncompany.api.user.UserMapper;
import com.example.constructioncompany.api.user.UserRq;
import com.example.constructioncompany.api.user.UserRs;
import com.example.constructioncompany.entity.UserEntity;
import com.example.constructioncompany.entity.UserRole;
import com.example.constructioncompany.repository.UserRepository;
import com.example.constructioncompany.service.UserService;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

  @Mock private UserRepository userRepository;

  @Mock private UserMapper userMapper;

  @InjectMocks private UserService userService;

  private UserEntity testUser;
  private UserRq testRq;
  private UserRs testRs;

  @BeforeEach
  void setUp() {
    testUser = new UserEntity();
    testUser.setId(1L);
    testUser.setEmail("test@example.com");
    testUser.setFirstName("Иван");
    testUser.setLastName("Петров");
    testUser.setUserRole(UserRole.CUSTOMER);

    testRq = new UserRq("Иван", "Петров", "test@example.com", "password123", UserRole.CUSTOMER);
    testRs = new UserRs(1L, "Иван", "Петров", "test@example.com", UserRole.CUSTOMER);
  }

  @Test
  void registerCustomer_shouldSetRoleAndReturnRs() {
    when(userMapper.RqToEntity(any(UserRq.class))).thenReturn(testUser);
    when(userRepository.save(any(UserEntity.class))).thenReturn(testUser);
    when(userMapper.EntityToRs(any(UserEntity.class))).thenReturn(testRs);
    UserRs result = userService.registerCustomer(testRq);

    assertNotNull(result);
    assertEquals("test@example.com", result.email());
    verify(userRepository).save(any(UserEntity.class));
    assertEquals(UserRole.CUSTOMER, testUser.getUserRole()); // Роль жёстко CUSTOMER
  }

  @Test
  void getById_shouldReturnUserWhenExists() {
    when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
    when(userMapper.EntityToRs(testUser)).thenReturn(testRs);
    UserRs result = userService.getById(1L);

    assertNotNull(result);
    assertEquals(1L, result.id());
  }

  @Test
  void getById_shouldThrowWhenNotFound() {
    when(userRepository.findById(99L)).thenReturn(Optional.empty());
    ResponseStatusException exception =
        assertThrows(ResponseStatusException.class, () -> userService.getById(99L));
    assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
  }

  @Test
  void getCustomers_shouldReturnPaginatedResult() {
    Page<UserEntity> userPage = new PageImpl<>(List.of(testUser));
    when(userRepository.findByUserRole(eq(UserRole.CUSTOMER), any())).thenReturn(userPage);
    when(userMapper.EntityToRs(testUser)).thenReturn(testRs);
    Page<UserRs> result = userService.getCustomers(PageRequest.of(0, 10));

    assertNotNull(result);
    assertEquals(1, result.getTotalElements());
  }

  @Test
  void delete_shouldThrowWhenNotFound() {
    when(userRepository.existsById(99L)).thenReturn(false);
    assertThrows(ResponseStatusException.class, () -> userService.delete(99L));
    verify(userRepository, never()).deleteById(any());
  }
}
