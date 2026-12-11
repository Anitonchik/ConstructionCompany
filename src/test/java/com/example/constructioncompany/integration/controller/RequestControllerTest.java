package com.example.constructioncompany.integration.controller;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.constructioncompany.api.request.RequestRq;
import com.example.constructioncompany.api.user.UserRq;
import com.example.constructioncompany.entity.UserRole;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class RequestControllerTest {

  @Autowired private MockMvc mockMvc;

  @Autowired private JsonMapper jsonMapper;

  private Long testUserId;

  private RequestPostProcessor adminUser() {
    return user("admin@example.com").roles("ADMIN");
  }

  private RequestPostProcessor customerUser() {
    return user("customer@example.com").roles("CUSTOMER");
  }

  @BeforeEach
  void setUp() throws Exception {
    UserRq userRq =
        new UserRq("Тест", "Заказчик", "requester@example.com", "password123", UserRole.CUSTOMER);
    String response =
        mockMvc
            .perform(
                post("/api/auth/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(jsonMapper.writeValueAsString(userRq)))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString();

    testUserId = jsonMapper.readTree(response).get("user").get("id").asLong();
  }

  @Test
  void create_shouldReturn201ForValidRequest() throws Exception {
    RequestRq requestRq = new RequestRq(testUserId, "Ремонт", "Нужен ремонт", List.of());

    mockMvc
        .perform(
            post("/api/requests")
                .with(customerUser())
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(requestRq)))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.name").value("Ремонт"))
        .andExpect(jsonPath("$.requestStatus").value("PENDING"));
  }

  @Test
  void getByUser_shouldReturnOwnRequests() throws Exception {
    RequestRq requestRq = new RequestRq(testUserId, "Ремонт", "Нужен ремонт", List.of());
    mockMvc
        .perform(
            post("/api/requests")
                .with(customerUser())
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(requestRq)))
        .andExpect(status().isCreated());

    mockMvc
        .perform(get("/api/requests/user/" + testUserId).with(customerUser()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content").isArray())
        .andExpect(jsonPath("$.content[0].name").value("Ремонт"));
  }

  @Test
  void getAll_shouldReturnAllRequests() throws Exception {
    mockMvc
        .perform(get("/api/requests").with(adminUser()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content").isArray());
  }

  @Test
  void approve_shouldChangeStatusToApproved() throws Exception {
    RequestRq requestRq = new RequestRq(testUserId, "Ремонт", "Нужен ремонт", List.of());
    String createResponse =
        mockMvc
            .perform(
                post("/api/requests")
                    .with(customerUser())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(jsonMapper.writeValueAsString(requestRq)))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString();

    Long requestId = jsonMapper.readTree(createResponse).get("id").asLong();

    mockMvc
        .perform(patch("/api/requests/" + requestId + "/approve").with(adminUser()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.requestStatus").value("APPROVED"));
  }

  @Test
  void reject_shouldChangeStatusToRejectedWithReason() throws Exception {
    RequestRq requestRq = new RequestRq(testUserId, "Ремонт", "Нужен ремонт", List.of());
    String createResponse =
        mockMvc
            .perform(
                post("/api/requests")
                    .with(customerUser())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(jsonMapper.writeValueAsString(requestRq)))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString();

    Long requestId = jsonMapper.readTree(createResponse).get("id").asLong();

    mockMvc
        .perform(
            patch("/api/requests/" + requestId + "/reject")
                .with(adminUser())
                .param("reason", "Дорого"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.requestStatus").value("REJECTED"))
        .andExpect(jsonPath("$.rejectionReason").value("Дорого"));
  }

  @Test
  void reject_shouldReturn400WhenReasonBlank() throws Exception {
    RequestRq requestRq = new RequestRq(testUserId, "Ремонт", "Нужен ремонт", List.of());
    String createResponse =
        mockMvc
            .perform(
                post("/api/requests")
                    .with(customerUser())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(jsonMapper.writeValueAsString(requestRq)))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString();

    Long requestId = jsonMapper.readTree(createResponse).get("id").asLong();

    mockMvc
        .perform(
            patch("/api/requests/" + requestId + "/reject")
                .with(adminUser())
                .param("reason", "   "))
        .andExpect(status().isBadRequest());
  }
}
