package com.example.constructioncompany.service;

import com.example.constructioncompany.api.auth.AuthRq;
import com.example.constructioncompany.api.auth.AuthRs;
import com.example.constructioncompany.api.user.UserMapper;
import com.example.constructioncompany.api.user.UserRq;
import com.example.constructioncompany.api.user.UserRs;
import com.example.constructioncompany.entity.UserEntity;
import com.example.constructioncompany.entity.UserRole;
import com.example.constructioncompany.repository.UserRepository;
import com.example.constructioncompany.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AuthService {

  private final UserRepository userRepository;
  private final UserMapper userMapper;
  private final PasswordEncoder passwordEncoder;
  private final JwtService jwtService;
  private final AuthenticationManager authenticationManager;

  @Transactional
  public AuthRs register(UserRq rq) {
    if (userRepository.findByEmail(rq.email()).isPresent()) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "User with this email already exists");
    }

    UserEntity entity = userMapper.RqToEntity(rq);
    entity.setUserRole(UserRole.CUSTOMER);
    entity.setPassword(passwordEncoder.encode(rq.password()));

    userRepository.save(entity);

    String token = jwtService.generateToken(entity.getEmail());
    UserRs userRs = userMapper.EntityToRs(entity);

    return new AuthRs(token, userRs);
  }

    public AuthRs login(AuthRq rq) {
        System.out.println("🔍 Начало login. Email: " + rq.email());

        UserEntity user = userRepository.findByEmail(rq.email())
                .orElseThrow(() -> {
                    System.out.println("❌ Пользователь с таким email НЕ НАЙДЕН в БД!");
                    return new UsernameNotFoundException("User not found");
                });
        UserRs userRs = userMapper.EntityToRs(user);


        System.out.println("✅ Пользователь найден! Сравниваем пароли...");

        boolean isPasswordMatch = passwordEncoder.matches(rq.password(), user.getPassword());
        System.out.println("🔑 Результат сравнения паролей: " + isPasswordMatch);

        if (!isPasswordMatch) {
            System.out.println("❌ ПАРОЛИ НЕ СОВПАДАЮТ!");
            throw new BadCredentialsException("Неверный пароль");
        }

        // ... дальше генерация токена
        String token = jwtService.generateToken(user.getEmail());
        System.out.println("🎉 Токен успешно сгенерирован!");

        return new AuthRs(token, userRs); // или как у тебя называется ответ
    }
}
