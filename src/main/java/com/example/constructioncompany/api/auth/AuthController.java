package com.example.constructioncompany.api.auth;

import com.example.constructioncompany.api.user.UserRq;
import com.example.constructioncompany.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

  private final AuthService authService;

  @PostMapping("/register")
  public ResponseEntity<AuthRs> register(@Valid @RequestBody UserRq rq) {
    return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(rq));
  }

  @PostMapping("/login")
  public ResponseEntity<AuthRs> login(@Valid @RequestBody AuthRq rq) {
    System.out.println(
        "✅ ЗАПРОС НА ЛОГИН ДОШЕЛ ДО КОНТРОЛЛЕРА! Email: " + rq.email()); // <-- ДОБАВЬ ЭТ
    return ResponseEntity.ok(authService.login(rq));
  }
}
