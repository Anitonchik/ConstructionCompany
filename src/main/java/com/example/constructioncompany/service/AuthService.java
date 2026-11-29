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
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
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
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(rq.email(), rq.password())
        );

        UserEntity user = userRepository.findByEmail(rq.email())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        String token = jwtService.generateToken(user.getEmail());
        UserRs userRs = userMapper.EntityToRs(user);

        return new AuthRs(token, userRs);
    }
}