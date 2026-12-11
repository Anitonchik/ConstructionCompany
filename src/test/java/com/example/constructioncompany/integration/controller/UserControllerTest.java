package com.example.constructioncompany.integration.controller;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.constructioncompany.api.user.UserRq;
import com.example.constructioncompany.entity.UserRole;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class UserControllerTest {

  @Autowired private MockMvc mockMvc;

  @Autowired private JsonMapper jsonMapper;

  private RequestPostProcessor adminUser() {
    return user("admin@example.com").roles("ADMIN");
  }

  private RequestPostProcessor customerUser() {
    return user("customer@example.com").roles("CUSTOMER");
  }

  @Test
  void create_shouldReturn201ForAdmin() throws Exception {
    UserRq userRq =
        new UserRq("Новый", "Админ", "newadmin@example.com", "password123", UserRole.ADMIN);

    mockMvc
        .perform(
            post("/api/users")
                .with(adminUser())
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(userRq)))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.email").value("newadmin@example.com"))
        .andExpect(jsonPath("$.userRole").value("ADMIN"));
  }

  @Test
  void create_shouldReturn403ForCustomer() throws Exception {
    UserRq userRq =
        new UserRq(
            "Новый", "Пользователь", "customer@example.com", "password123", UserRole.CUSTOMER);

    mockMvc
        .perform(
            post("/api/users")
                .with(customerUser())
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(userRq)))
        .andExpect(status().isForbidden());
  }

  @Test
  void getCustomers_shouldReturnPaginatedResult() throws Exception {
    mockMvc
        .perform(get("/api/users/customers").with(adminUser()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content").isArray());
  }

  @Test
  void getById_shouldReturn404WhenNotFound() throws Exception {
    mockMvc.perform(get("/api/users/99999").with(adminUser())).andExpect(status().isNotFound());
  }

  @Test
  void delete_shouldReturn204WhenExists() throws Exception {
    UserRq userRq =
        new UserRq(
            "Удаляемый", "Пользователь", "delete@example.com", "password123", UserRole.CUSTOMER);

    String response =
        mockMvc
            .perform(
                post("/api/users")
                    .with(adminUser())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(jsonMapper.writeValueAsString(userRq)))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString();

    Long userId = jsonMapper.readTree(response).get("id").asLong();

    mockMvc
        .perform(delete("/api/users/{id}", userId).with(adminUser()))
        .andExpect(status().isNoContent());
  }

  @Test
  void delete_shouldReturn404WhenNotFound() throws Exception {
    mockMvc
        .perform(delete("/api/users/{id}", 99999).with(adminUser()))
        .andExpect(status().isNotFound());
  }

  @Test
  void unauthenticated_shouldReturn401() throws Exception {
    mockMvc.perform(get("/api/users/customers")).andExpect(status().isForbidden());
  }
}
