package com.example.constructioncompany.api.request;

import com.example.constructioncompany.service.RequestService;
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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/requests")
@RequiredArgsConstructor
public class RequestController {

  private final RequestService requestService;

  @PostMapping
  public ResponseEntity<RequestRs> create(@Valid @RequestBody RequestRq rq) {
    RequestRs created = requestService.create(rq);
    return ResponseEntity.status(HttpStatus.CREATED).body(created);
  }

  @GetMapping("/{id}")
  public ResponseEntity<RequestRs> getById(@PathVariable Long id) {
    return ResponseEntity.ok(requestService.getById(id));
  }

  @GetMapping("/user/{userId}")
  public ResponseEntity<Page<RequestRs>> getByUser(
      @PathVariable Long userId,
      @ParameterObject
          @PageableDefault(page = 0, size = 10, sort = "id", direction = Sort.Direction.ASC)
          Pageable pageable) {
    return ResponseEntity.ok(requestService.getByUser(userId, pageable));
  }

  @GetMapping
  public ResponseEntity<Page<RequestRs>> getAll(
      @ParameterObject
          @PageableDefault(page = 0, size = 10, sort = "id", direction = Sort.Direction.ASC)
          Pageable pageable) {
    return ResponseEntity.ok(requestService.getAll(pageable));
  }

  @PatchMapping("/{id}/approve")
  public ResponseEntity<RequestRs> approve(@PathVariable Long id) {
    return ResponseEntity.ok(requestService.approve(id));
  }

  @PatchMapping("/{id}/reject")
  public ResponseEntity<RequestRs> reject(@PathVariable Long id, @RequestParam String reason) {
    return ResponseEntity.ok(requestService.reject(id, reason));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable Long id) {
    requestService.delete(id);
    return ResponseEntity.noContent().build();
  }
}
