package com.example.constructioncompany.service;

import com.example.constructioncompany.api.project.ProjectMapper;
import com.example.constructioncompany.api.project.ProjectRq;
import com.example.constructioncompany.api.project.ProjectRs;
import com.example.constructioncompany.entity.ProjectEntity;
import com.example.constructioncompany.entity.ProjectStatus;
import com.example.constructioncompany.entity.RequestEntity;
import com.example.constructioncompany.entity.RequestStatus;
import com.example.constructioncompany.repository.ProjectRepository;
import com.example.constructioncompany.repository.RequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class ProjectService {

  private final ProjectRepository projectRepository;
  private final RequestRepository requestRepository;
  private final ProjectMapper projectMapper;

  public Page<ProjectRs> getAll(Pageable pageable) {
    return projectRepository.findAll(pageable).map(projectMapper::EntityToRs);
  }

  public Page<ProjectRs> getAllByUser(Long userId, Pageable pageable) {
    return projectRepository.findByRequest_User_Id(userId, pageable).map(projectMapper::EntityToRs);
  }

  public ProjectRs getById(Long id) {
    ProjectEntity entity =
        projectRepository
            .findById(id)
            .orElseThrow(
                () ->
                    new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found: " + id));
    return projectMapper.EntityToRs(entity);
  }

  @Transactional
  public ProjectRs create(ProjectRq rq) {
    ProjectEntity entity = projectMapper.RqToEntity(rq);

    if (rq.requestId() != null) {
      RequestEntity request =
          requestRepository
              .findById(rq.requestId())
              .orElseThrow(
                  () ->
                      new ResponseStatusException(
                          HttpStatus.NOT_FOUND, "Request not found: " + rq.requestId()));

      if (request.getRequestStatus() != RequestStatus.APPROVED) {
        throw new ResponseStatusException(
            HttpStatus.BAD_REQUEST, "Project can only be created from an approved request");
      }

      entity.setRequest(request);

      if (entity.getName() == null || entity.getName().isBlank()) {
        entity.setName(request.getName());
      }
      if (entity.getDescription() == null || entity.getDescription().isBlank()) {
        entity.setDescription(request.getDescription());
      }
    }

    if (entity.getProjectStatus() == null) {
      entity.setProjectStatus(ProjectStatus.PLANNING);
    }

    if (entity.getDeadlineDate() == null && rq.requestId() != null) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No deadline specified");
    }

    projectRepository.save(entity);
    return projectMapper.EntityToRs(entity);
  }

  @Transactional
  public ProjectRs changeStatus(Long id, ProjectStatus newStatus) {
    ProjectEntity entity =
        projectRepository
            .findById(id)
            .orElseThrow(
                () ->
                    new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found: " + id));
    entity.setProjectStatus(newStatus);
    projectRepository.save(entity);
    return projectMapper.EntityToRs(entity);
  }

  @Transactional
  public ProjectRs update(Long id, ProjectRq rq) {
    ProjectEntity entity =
        projectRepository
            .findById(id)
            .orElseThrow(
                () ->
                    new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found: " + id));
    projectMapper.UpdateRqToEntity(rq, entity);
    projectRepository.save(entity);
    return projectMapper.EntityToRs(entity);
  }

  @Transactional
  public void delete(Long id) {
    if (!projectRepository.existsById(id)) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found: " + id);
    }
    projectRepository.deleteById(id);
  }
}
