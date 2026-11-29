package com.example.constructioncompany.service;

import com.example.constructioncompany.api.service.ServiceMapper;
import com.example.constructioncompany.api.service.ServiceRq;
import com.example.constructioncompany.api.service.ServiceRs;
import com.example.constructioncompany.entity.ServiceEntity;
import com.example.constructioncompany.repository.ServiceRepository;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class ServiceService {

  private final ServiceRepository serviceRepository;
  private final ServiceMapper serviceMapper;

  @Transactional
  public ServiceRs create(ServiceRq rq) {
    ServiceEntity entity = serviceMapper.RqToEntity(rq);
    entity.setCreatedAt(LocalDateTime.now());
    serviceRepository.save(entity);
    return serviceMapper.EntityToRs(entity);
  }

  public ServiceRs getById(Long id) {
    ServiceEntity entity =
        serviceRepository
            .findById(id)
            .orElseThrow(
                () ->
                    new ResponseStatusException(HttpStatus.NOT_FOUND, "Service not found: " + id));
    return serviceMapper.EntityToRs(entity);
  }

  public Page<ServiceRs> getAll(Pageable pageable) {
    return serviceRepository.findAll(pageable).map(serviceMapper::EntityToRs);
  }

  @Transactional
  public ServiceRs update(Long id, ServiceRq rq) {
    ServiceEntity entity =
        serviceRepository
            .findById(id)
            .orElseThrow(
                () ->
                    new ResponseStatusException(HttpStatus.NOT_FOUND, "Service not found: " + id));
    serviceMapper.UpdateRqToEntity(rq, entity);
    serviceRepository.save(entity);
    return serviceMapper.EntityToRs(entity);
  }

  @Transactional
  public void delete(Long id) {
    if (!serviceRepository.existsById(id)) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Service not found: " + id);
    }
    serviceRepository.deleteById(id);
  }
}
