package com.example.constructioncompany.api.user;

import com.example.constructioncompany.service.UserService;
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
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

  private final UserService userService;
  private final UserMapper userMapper;

  @PostMapping("/register")
  public ResponseEntity<UserRs> registerCustomer(@Valid @RequestBody UserRq rq) {
    UserRs created = userService.registerCustomer(rq);
    return ResponseEntity.status(HttpStatus.CREATED).body(created);
  }

  @PostMapping
  public ResponseEntity<UserRs> create(@Valid @RequestBody UserRq rq) {
    UserRs created = userService.create(rq);
    return ResponseEntity.status(HttpStatus.CREATED).body(created);
  }

  @GetMapping("/{id}")
  public ResponseEntity<UserRs> getById(@PathVariable Long id) {
    return ResponseEntity.ok(userService.getById(id));
  }

  @GetMapping("/customers")
  public ResponseEntity<Page<UserRs>> getCustomers(
      @ParameterObject
          @PageableDefault(page = 0, size = 10, sort = "id", direction = Sort.Direction.ASC)
          Pageable pageable) {
    return ResponseEntity.ok(userService.getCustomers(pageable));
  }

  @PutMapping("/{id}")
  public ResponseEntity<UserRs> update(@PathVariable Long id, @Valid @RequestBody UserRq rq) {
    return ResponseEntity.ok(userService.update(id, rq));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable Long id) {
    userService.delete(id);
    return ResponseEntity.noContent().build();
  }
}
