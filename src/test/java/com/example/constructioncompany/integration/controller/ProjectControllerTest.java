package com.example.constructioncompany.integration.controller;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.constructioncompany.api.project.ProjectRq;
import com.example.constructioncompany.entity.ProjectStatus;
import java.time.LocalDateTime;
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
class ProjectControllerTest {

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
    ProjectRq projectRq =
        new ProjectRq(
            null,
            "Новый проект",
            "Описание",
            ProjectStatus.PLANNING,
            LocalDateTime.now(),
            LocalDateTime.now().plusDays(30));

    mockMvc
        .perform(
            post("/api/projects")
                .with(adminUser())
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(projectRq)))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.name").value("Новый проект"))
        .andExpect(jsonPath("$.projectStatus").value("PLANNING"));
  }

  @Test
  void getAll_shouldReturn200ForAnonymous() throws Exception {
    mockMvc
        .perform(get("/api/projects"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content").isArray());
  }

  @Test
  void changeStatus_shouldUpdateProjectStatus() throws Exception {
    ProjectRq projectRq =
        new ProjectRq(
            null,
            "Проект",
            "Описание",
            ProjectStatus.PLANNING,
            LocalDateTime.now(),
            LocalDateTime.now().plusDays(30));
    String createResponse =
        mockMvc
            .perform(
                post("/api/projects")
                    .with(adminUser())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(jsonMapper.writeValueAsString(projectRq)))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString();

    Long projectId = jsonMapper.readTree(createResponse).get("id").asLong();

    mockMvc
        .perform(
            patch("/api/projects/" + projectId + "/status")
                .with(adminUser())
                .param("newStatus", "IN_PROGRESS"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.projectStatus").value("IN_PROGRESS"));
  }

  @Test
  void getById_shouldReturn404WhenNotFound() throws Exception {
    mockMvc.perform(get("/api/projects/99999").with(adminUser())).andExpect(status().isNotFound());
  }

  @Test
  void delete_shouldReturn204WhenExists() throws Exception {
    ProjectRq projectRq =
        new ProjectRq(
            null,
            "Проект",
            "Описание",
            ProjectStatus.PLANNING,
            LocalDateTime.now(),
            LocalDateTime.now().plusDays(30));
    String createResponse =
        mockMvc
            .perform(
                post("/api/projects")
                    .with(adminUser())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(jsonMapper.writeValueAsString(projectRq)))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString();

    Long projectId = jsonMapper.readTree(createResponse).get("id").asLong();

    mockMvc
        .perform(delete("/api/projects/" + projectId).with(adminUser()))
        .andExpect(status().isNoContent());
  }
}
