package com.example.constructioncompany.integration.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.constructioncompany.api.auth.AuthRq;
import com.example.constructioncompany.api.user.UserRq;
import com.example.constructioncompany.entity.UserRole;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class AuthControllerTest {

  @Autowired private MockMvc mockMvc;

  @Autowired private JsonMapper jsonMapper;

  @Test
  void register_shouldCreateCustomerAndReturnToken() throws Exception {
    UserRq registerRq =
        new UserRq("Новый", "Пользователь", "new@example.com", "password123", UserRole.CUSTOMER);

    mockMvc
        .perform(
            post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(registerRq)))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.token").exists())
        .andExpect(jsonPath("$.user.email").value("new@example.com"))
        .andExpect(jsonPath("$.user.userRole").value("CUSTOMER"));
  }

  @Test
  void login_shouldReturnTokenForValidCredentials() throws Exception {
    UserRq registerRq =
        new UserRq("Тест", "Логин", "login@example.com", "password123", UserRole.CUSTOMER);

    mockMvc
        .perform(
            post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(registerRq)))
        .andExpect(status().isCreated());

    AuthRq loginRq = new AuthRq("login@example.com", "password123");

    mockMvc
        .perform(
            post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(loginRq)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.token").exists())
        .andExpect(jsonPath("$.user.email").value("login@example.com"));
  }

  @Test
  void login_shouldReturn401ForInvalidCredentials() throws Exception {
    AuthRq loginRq = new AuthRq("nonexistent@example.com", "wrongpassword");

    mockMvc
        .perform(
            post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(loginRq)))
        .andExpect(status().isForbidden());
  }

  @Test
  void register_shouldReturn409ForDuplicateEmail() throws Exception {
    UserRq registerRq =
        new UserRq(
            "Первый", "Пользователь", "duplicate@example.com", "password123", UserRole.CUSTOMER);

    mockMvc
        .perform(
            post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(registerRq)))
        .andExpect(status().isCreated());

    mockMvc
        .perform(
            post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(registerRq)))
        .andExpect(status().isConflict());
  }
}
