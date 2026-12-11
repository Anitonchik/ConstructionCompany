package com.example.constructioncompany.api.service;

import com.example.constructioncompany.service.ServiceService;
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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/services")
@RequiredArgsConstructor
public class ServiceController {

  private final ServiceService serviceService;

  @PostMapping
  public ResponseEntity<ServiceRs> create(@Valid @RequestBody ServiceRq rq) {
    ServiceRs created = serviceService.create(rq);
    return ResponseEntity.status(HttpStatus.CREATED).body(created);
  }

  @GetMapping("/{id}")
  public ResponseEntity<ServiceRs> getById(@PathVariable Long id) {
    return ResponseEntity.ok(serviceService.getById(id));
  }

  @GetMapping
  public ResponseEntity<Page<ServiceRs>> getAll(
      @ParameterObject
          @PageableDefault(page = 0, size = 10, sort = "id", direction = Sort.Direction.ASC)
          Pageable pageable) {
    return ResponseEntity.ok(serviceService.getAll(pageable));
  }

  @PutMapping("/{id}")
  public ResponseEntity<ServiceRs> update(@PathVariable Long id, @Valid @RequestBody ServiceRq rq) {
    return ResponseEntity.ok(serviceService.update(id, rq));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable Long id) {
    serviceService.delete(id);
    return ResponseEntity.noContent().build();
  }
}
