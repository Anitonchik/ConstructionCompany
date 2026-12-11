package com.example.constructioncompany.unit.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.constructioncompany.api.auth.AuthRq;
import com.example.constructioncompany.api.auth.AuthRs;
import com.example.constructioncompany.api.user.UserMapper;
import com.example.constructioncompany.api.user.UserRq;
import com.example.constructioncompany.api.user.UserRs;
import com.example.constructioncompany.entity.UserEntity;
import com.example.constructioncompany.entity.UserRole;
import com.example.constructioncompany.repository.UserRepository;
import com.example.constructioncompany.security.JwtService;
import com.example.constructioncompany.service.AuthService;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

  @Mock private UserRepository userRepository;

  @Mock private UserMapper userMapper;

  @Mock private PasswordEncoder passwordEncoder;

  @Mock private JwtService jwtService;

  @Mock private AuthenticationManager authenticationManager;

  @InjectMocks private AuthService authService;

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
    testUser.setPassword("hashedPassword");

    testRq = new UserRq("Иван", "Петров", "test@example.com", "password123", UserRole.CUSTOMER);
    testRs = new UserRs(1L, "Иван", "Петров", "test@example.com", UserRole.CUSTOMER);
  }

  @Test
  void register_shouldCreateCustomerAndReturnToken() {
    when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.empty());
    when(userMapper.RqToEntity(any())).thenReturn(testUser);
    when(passwordEncoder.encode("password123")).thenReturn("hashedPassword");
    when(userRepository.save(any())).thenReturn(testUser);
    when(jwtService.generateToken("test@example.com")).thenReturn("jwt-token");
    when(userMapper.EntityToRs(any())).thenReturn(testRs);

    AuthRs result = authService.register(testRq);

    assertNotNull(result);
    assertEquals("jwt-token", result.token());
    assertEquals(UserRole.CUSTOMER, testUser.getUserRole()); // Роль жёстко CUSTOMER
    assertEquals("hashedPassword", testUser.getPassword()); // Пароль захэширован
    verify(userRepository).save(any());
  }

  @Test
  void register_shouldThrowWhenEmailExists() {
    when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));

    ResponseStatusException exception =
        assertThrows(ResponseStatusException.class, () -> authService.register(testRq));
    assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
    verify(userRepository, never()).save(any());
  }

  @Test
  void login_shouldReturnTokenForValidCredentials() {
    AuthRq loginRq = new AuthRq("test@example.com", "password123");

    when(passwordEncoder.matches("password123", "hashedPassword")).thenReturn(true);
    when(jwtService.generateToken("test@example.com")).thenReturn("jwt-token");
    when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));
    when(userMapper.EntityToRs(testUser)).thenReturn(testRs);

    AuthRs result = authService.login(loginRq);

    assertNotNull(result);
    assertEquals("jwt-token", result.token());

    verify(passwordEncoder).matches("password123", "hashedPassword");
    verify(jwtService).generateToken("test@example.com");
  }

  @Test
  void login_shouldThrowWhenUserNotFound() {
    AuthRq loginRq = new AuthRq("nonexistent@example.com", "password123");
    when(userRepository.findByEmail("nonexistent@example.com")).thenReturn(Optional.empty());

    assertThrows(UsernameNotFoundException.class, () -> authService.login(loginRq));
  }
}
