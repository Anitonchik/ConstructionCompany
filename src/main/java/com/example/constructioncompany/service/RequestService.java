package com.example.constructioncompany.service;

import com.example.constructioncompany.api.request.RequestMapper;
import com.example.constructioncompany.api.request.RequestRq;
import com.example.constructioncompany.api.request.RequestRs;
import com.example.constructioncompany.entity.RequestEntity;
import com.example.constructioncompany.entity.RequestStatus;
import com.example.constructioncompany.entity.ServiceEntity;
import com.example.constructioncompany.entity.UserEntity;
import com.example.constructioncompany.repository.ProjectRepository;
import com.example.constructioncompany.repository.RequestRepository;
import com.example.constructioncompany.repository.ServiceRepository;
import com.example.constructioncompany.repository.UserRepository;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class RequestService {

  private final RequestRepository requestRepository;
  private final UserRepository userRepository;
  private final ServiceRepository serviceRepository;
  private final ProjectRepository projectRepository;
  private final RequestMapper requestMapper;

  @Transactional
  public RequestRs create(RequestRq rq) {
    UserEntity user =
        userRepository
            .findById(rq.userId())
            .orElseThrow(
                () ->
                    new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found: " + rq.userId()));

    List<ServiceEntity> services = serviceRepository.findAllById(rq.serviceIds());
    if (services.size() != rq.serviceIds().size()) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "One or more services not found");
    }

    RequestEntity entity = requestMapper.RqToEntity(rq);
    entity.setUser(user);
    entity.setServices(services);
    entity.setCreatedAt(LocalDateTime.now());
    entity.setRequestStatus(RequestStatus.PENDING);

    requestRepository.save(entity);
    return requestMapper.EntityToRs(entity);
  }

  public RequestRs getById(Long id) {
    RequestEntity entity =
        requestRepository
            .findById(id)
            .orElseThrow(
                () ->
                    new ResponseStatusException(HttpStatus.NOT_FOUND, "Request not found: " + id));
    return requestMapper.EntityToRs(entity);
  }

  public Page<RequestRs> getByUser(Long userId, Pageable pageable) {
    return requestRepository.findByUser_Id(userId, pageable).map(requestMapper::EntityToRs);
  }

  public Page<RequestRs> getAll(Pageable pageable) {
    return requestRepository.findAll(pageable).map(requestMapper::EntityToRs);
  }

  @Transactional
  public RequestRs approve(Long id) {
    RequestEntity entity =
        requestRepository
            .findById(id)
            .orElseThrow(
                () ->
                    new ResponseStatusException(HttpStatus.NOT_FOUND, "Request not found: " + id));

    if (entity.getRequestStatus() != RequestStatus.PENDING) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Request is not pending");
    }

    entity.setRequestStatus(RequestStatus.APPROVED);
    requestRepository.save(entity);

    return requestMapper.EntityToRs(entity);
  }

  @Transactional
  public RequestRs reject(Long id, String reason) {
    if (reason == null || reason.isBlank()) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Rejection reason is required");
    }

    RequestEntity entity =
        requestRepository
            .findById(id)
            .orElseThrow(
                () ->
                    new ResponseStatusException(HttpStatus.NOT_FOUND, "Request not found: " + id));

    if (entity.getRequestStatus() != RequestStatus.PENDING) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Request is not pending");
    }

    entity.setRequestStatus(RequestStatus.REJECTED);
    entity.setRejectionReason(reason);
    requestRepository.save(entity);

    return requestMapper.EntityToRs(entity);
  }

  @Transactional
  public void delete(Long id) {
    if (!requestRepository.existsById(id)) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Request not found: " + id);
    }
    requestRepository.deleteById(id);
  }
}
