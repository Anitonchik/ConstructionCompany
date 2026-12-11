package com.example.constructioncompany.unit.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.constructioncompany.api.project.ProjectMapper;
import com.example.constructioncompany.api.project.ProjectRq;
import com.example.constructioncompany.api.project.ProjectRs;
import com.example.constructioncompany.entity.ProjectEntity;
import com.example.constructioncompany.entity.ProjectStatus;
import com.example.constructioncompany.entity.RequestEntity;
import com.example.constructioncompany.entity.RequestStatus;
import com.example.constructioncompany.repository.ProjectRepository;
import com.example.constructioncompany.repository.RequestRepository;
import com.example.constructioncompany.service.ProjectService;
import java.time.LocalDateTime;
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
import org.springframework.data.domain.Pageable;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {

  @Mock private ProjectRepository projectRepository;

  @Mock private RequestRepository requestRepository;

  @Mock private ProjectMapper projectMapper;

  @InjectMocks private ProjectService projectService;

  private ProjectEntity testEntity;
  private ProjectRq testRq;
  private ProjectRs testRs;

  @BeforeEach
  void setUp() {
    testEntity = new ProjectEntity();
    testEntity.setId(1L);
    testEntity.setName("Проект А");
    testEntity.setDescription("Описание");
    testEntity.setProjectStatus(ProjectStatus.PLANNING);
    testEntity.setStartDate(LocalDateTime.now());
    testEntity.setDeadlineDate(LocalDateTime.now().plusDays(30));

    testRq =
        new ProjectRq(
            null,
            "Проект А",
            "Описание",
            ProjectStatus.PLANNING,
            LocalDateTime.now(),
            LocalDateTime.now().plusDays(30));
    testRs =
        new ProjectRs(
            1L,
            null,
            "Проект А",
            "Описание",
            ProjectStatus.PLANNING,
            LocalDateTime.now(),
            LocalDateTime.now().plusDays(30));
  }

  @Test
  void getAll_shouldReturnPaginatedResult() {
    Page<ProjectEntity> page = new PageImpl<>(List.of(testEntity));
    when(projectRepository.findAll(any(Pageable.class))).thenReturn(page);
    when(projectMapper.EntityToRs(any())).thenReturn(testRs);

    Page<ProjectRs> result = projectService.getAll(PageRequest.of(0, 10));

    assertEquals(1, result.getTotalElements());
  }

  @Test
  void getById_shouldReturnProjectWhenExists() {
    when(projectRepository.findById(1L)).thenReturn(Optional.of(testEntity));
    when(projectMapper.EntityToRs(testEntity)).thenReturn(testRs);

    ProjectRs result = projectService.getById(1L);

    assertNotNull(result);
    assertEquals("Проект А", result.name());
  }

  @Test
  void getById_shouldThrowWhenNotFound() {
    when(projectRepository.findById(99L)).thenReturn(Optional.empty());

    assertThrows(ResponseStatusException.class, () -> projectService.getById(99L));
  }

  @Test
  void create_shouldSetDefaultStatusWhenNull() {
    ProjectRq rqWithoutStatus =
        new ProjectRq(
            null,
            "Проект Б",
            "Описание",
            null,
            LocalDateTime.now(),
            LocalDateTime.now().plusDays(10));
    when(projectMapper.RqToEntity(any())).thenReturn(testEntity);
    when(projectRepository.save(any())).thenReturn(testEntity);
    when(projectMapper.EntityToRs(any())).thenReturn(testRs);

    projectService.create(rqWithoutStatus);

    assertEquals(ProjectStatus.PLANNING, testEntity.getProjectStatus());
  }

  @Test
  void create_shouldLinkRequestWhenIdProvided() {
    RequestEntity request = new RequestEntity();
    request.setId(10L);
    request.setRequestStatus(RequestStatus.APPROVED);
    request.setName("Заявка");
    request.setDescription("Описание заявки");

    ProjectRq rqWithRequest =
        new ProjectRq(
            10L,
            "Проект",
            "Описание",
            ProjectStatus.PLANNING,
            LocalDateTime.now(),
            LocalDateTime.now().plusDays(10));

    when(projectMapper.RqToEntity(any())).thenReturn(testEntity);
    when(requestRepository.findById(10L)).thenReturn(Optional.of(request));
    when(projectRepository.save(any())).thenReturn(testEntity);
    when(projectMapper.EntityToRs(any())).thenReturn(testRs);

    projectService.create(rqWithRequest);

    assertEquals(request, testEntity.getRequest());
  }

  @Test
  void create_shouldThrowWhenRequestNotFound() {
    ProjectRq rqWithInvalidRequest =
        new ProjectRq(
            999L,
            "Проект",
            "Описание",
            ProjectStatus.PLANNING,
            LocalDateTime.now(),
            LocalDateTime.now().plusDays(10));
    when(projectMapper.RqToEntity(any())).thenReturn(testEntity);
    when(requestRepository.findById(999L)).thenReturn(Optional.empty());

    assertThrows(ResponseStatusException.class, () -> projectService.create(rqWithInvalidRequest));
  }

  @Test
  void create_shouldThrowWhenRequestNotApproved() {
    RequestEntity request = new RequestEntity();
    request.setId(10L);
    request.setRequestStatus(RequestStatus.PENDING); // Не APPROVED!

    ProjectRq rqWithPendingRequest =
        new ProjectRq(
            10L,
            "Проект",
            "Описание",
            ProjectStatus.PLANNING,
            LocalDateTime.now(),
            LocalDateTime.now().plusDays(10));

    when(projectMapper.RqToEntity(any())).thenReturn(testEntity);
    when(requestRepository.findById(10L)).thenReturn(Optional.of(request));

    assertThrows(ResponseStatusException.class, () -> projectService.create(rqWithPendingRequest));
  }

  @Test
  void changeStatus_shouldUpdateStatus() {
    when(projectRepository.findById(1L)).thenReturn(Optional.of(testEntity));
    when(projectRepository.save(any())).thenReturn(testEntity);
    when(projectMapper.EntityToRs(any())).thenReturn(testRs);

    projectService.changeStatus(1L, ProjectStatus.IN_PROGRESS);

    assertEquals(ProjectStatus.IN_PROGRESS, testEntity.getProjectStatus());
    verify(projectRepository).save(any());
  }

  @Test
  void update_shouldSaveUpdatedEntity() {
    when(projectRepository.findById(1L)).thenReturn(Optional.of(testEntity));
    when(projectRepository.save(any())).thenReturn(testEntity);
    when(projectMapper.EntityToRs(any())).thenReturn(testRs);

    projectService.update(1L, testRq);

    verify(projectRepository).save(any());
  }

  @Test
  void delete_shouldThrowWhenNotFound() {
    when(projectRepository.existsById(99L)).thenReturn(false);

    assertThrows(ResponseStatusException.class, () -> projectService.delete(99L));
  }

  @Test
  void delete_shouldSucceedWhenExists() {
    when(projectRepository.existsById(1L)).thenReturn(true);

    projectService.delete(1L);

    verify(projectRepository).deleteById(1L);
  }
}
