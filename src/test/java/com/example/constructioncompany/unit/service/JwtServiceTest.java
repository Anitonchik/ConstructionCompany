package com.example.constructioncompany.unit.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.constructioncompany.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class JwtServiceTest {

  private JwtService jwtService;
  private String secretKey =
      "TestSecretKeyForTestingPurposesOnlyMustBeAtLeast256BitsLongForHmacSha256Algorithm1234567890";
  private long expiration = 86400000L;

  @BeforeEach
  void setUp() {
    jwtService = new JwtService();
    ReflectionTestUtils.setField(jwtService, "secretKey", secretKey);
    ReflectionTestUtils.setField(jwtService, "jwtExpiration", expiration);
  }

  @Test
  void generateToken_shouldCreateValidToken() {
    String token = jwtService.generateToken("test@example.com");

    assertNotNull(token);
    assertTrue(token.length() > 0);
  }

  @Test
  void extractUsername_shouldReturnCorrectEmail() {
    String token = jwtService.generateToken("test@example.com");

    String username = jwtService.extractUsername(token);

    assertEquals("test@example.com", username);
  }

  @Test
  void isTokenValid_shouldReturnTrueForValidToken() {
    String token = jwtService.generateToken("test@example.com");

    boolean isValid = jwtService.isTokenValid(token, "test@example.com");

    assertTrue(isValid);
  }

  @Test
  void isTokenValid_shouldReturnFalseForWrongEmail() {
    String token = jwtService.generateToken("test@example.com");

    boolean isValid = jwtService.isTokenValid(token, "wrong@example.com");

    assertFalse(isValid);
  }

  @Test
  void isTokenValid_shouldReturnFalseForExpiredToken() {
    ReflectionTestUtils.setField(jwtService, "jwtExpiration", -1000L);
    String token = jwtService.generateToken("test@example.com");

    boolean isValid = jwtService.isTokenValid(token, "test@example.com");

    assertFalse(isValid);
  }
}
