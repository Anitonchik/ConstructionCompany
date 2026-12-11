package com.example.constructioncompany.api.project;

import com.example.constructioncompany.entity.ProjectStatus;
import com.example.constructioncompany.service.ProjectService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
public class ProjectController {

  private final ProjectService projectService;

  @PostMapping
  public ResponseEntity<ProjectRs> create(@Valid @RequestBody ProjectRq rq) {
    ProjectRs created = projectService.create(rq);
    return ResponseEntity.status(HttpStatus.CREATED).body(created);
  }

  @GetMapping("/{id}")
  public ResponseEntity<ProjectRs> getById(@PathVariable Long id) {
    return ResponseEntity.ok(projectService.getById(id));
  }

  @GetMapping
  public ResponseEntity<Page<ProjectRs>> getAll(
      @ParameterObject
          @PageableDefault(page = 0, size = 10, sort = "id", direction = Sort.Direction.ASC)
          Pageable pageable) {
    return ResponseEntity.ok(projectService.getAll(pageable));
  }

  @GetMapping("/user/{userId}")
  public ResponseEntity<Page<ProjectRs>> getAllByUser(
      @PathVariable Long userId,
      @ParameterObject
          @PageableDefault(page = 0, size = 10, sort = "id", direction = Sort.Direction.ASC)
          Pageable pageable) {
    return ResponseEntity.ok(projectService.getAllByUser(userId, pageable));
  }

  @PatchMapping("/{id}/status")
  public ResponseEntity<ProjectRs> changeStatus(
      @PathVariable Long id, @RequestParam ProjectStatus newStatus) {
    return ResponseEntity.ok(projectService.changeStatus(id, newStatus));
  }

  @PutMapping("/{id}")
  public ResponseEntity<ProjectRs> update(@PathVariable Long id, @Valid @RequestBody ProjectRq rq) {
    return ResponseEntity.ok(projectService.update(id, rq));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable Long id) {
    projectService.delete(id);
    return ResponseEntity.noContent().build();
  }
}
