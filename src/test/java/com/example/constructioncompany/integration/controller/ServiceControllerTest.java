package com.example.constructioncompany.integration.controller;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.constructioncompany.api.service.ServiceRq;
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
class ServiceControllerTest {

  @Autowired private MockMvc mockMvc;

  @Autowired private JsonMapper jsonMapper;

  private ServiceRq testServiceRq;

  private RequestPostProcessor adminUser() {
    return user("admin@example.com").roles("ADMIN");
  }

  private RequestPostProcessor customerUser() {
    return user("customer@example.com").roles("CUSTOMER");
  }

  @BeforeEach
  void setUp() {
    testServiceRq = new ServiceRq("Ремонт квартиры", "Полный ремонт под ключ", 150000.00, 30);
  }

  @Test
  void create_shouldReturn201ForAdmin() throws Exception {
    mockMvc
        .perform(
            post("/api/services")
                .with(adminUser())
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(testServiceRq)))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.name").value("Ремонт квартиры"))
        .andExpect(jsonPath("$.price").value(150000.00));
  }

  @Test
  void getAll_shouldReturn200ForAnonymous() throws Exception {
    mockMvc
        .perform(get("/api/services"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content").isArray());
  }

  @Test
  void update_shouldReturn200ForAdmin() throws Exception {
    String createResponse =
        mockMvc
            .perform(
                post("/api/services")
                    .with(adminUser())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(jsonMapper.writeValueAsString(testServiceRq)))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString();

    Long serviceId = jsonMapper.readTree(createResponse).get("id").asLong();

    ServiceRq updateRq = new ServiceRq("Обновлённый ремонт", "Новое описание", 200000.00, 45);

    mockMvc
        .perform(
            put("/api/services/" + serviceId)
                .with(adminUser())
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(updateRq)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name").value("Обновлённый ремонт"));
  }
}
