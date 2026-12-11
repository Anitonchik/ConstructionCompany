package com.example.constructioncompany.unit.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.constructioncompany.api.service.ServiceMapper;
import com.example.constructioncompany.api.service.ServiceRq;
import com.example.constructioncompany.api.service.ServiceRs;
import com.example.constructioncompany.entity.ServiceEntity;
import com.example.constructioncompany.repository.ServiceRepository;
import com.example.constructioncompany.service.ServiceService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class ServiceServiceTest {

  @Mock private ServiceRepository serviceRepository;

  @Mock private ServiceMapper serviceMapper;

  @InjectMocks private ServiceService serviceService;

  private ServiceEntity testEntity;
  private ServiceRq testRq;
  private ServiceRs testRs;

  @BeforeEach
  void setUp() {
    testEntity = new ServiceEntity();
    testEntity.setId(1L);
    testEntity.setName("Ремонт");
    testEntity.setDescription("Ремонт под ключ");
    testEntity.setPrice(BigDecimal.valueOf(150000));
    testEntity.setDurationDays(30);
    testEntity.setCreatedAt(LocalDateTime.now());

    testRq = new ServiceRq("Ремонт", "Ремонт под ключ", 150000.0, 30);
    testRs = new ServiceRs(1L, "Ремонт", "Ремонт под ключ", 150000.0, 30, LocalDateTime.now());
  }

  @Test
  void create_shouldSetCreatedAtAndSave() {
    when(serviceMapper.RqToEntity(any())).thenReturn(testEntity);
    when(serviceRepository.save(any())).thenReturn(testEntity);
    when(serviceMapper.EntityToRs(any())).thenReturn(testRs);

    ServiceRs result = serviceService.create(testRq);

    assertNotNull(result);
    assertNotNull(testEntity.getCreatedAt());
    verify(serviceRepository).save(any());
  }

  @Test
  void getById_shouldReturnServiceWhenExists() {
    when(serviceRepository.findById(1L)).thenReturn(Optional.of(testEntity));
    when(serviceMapper.EntityToRs(testEntity)).thenReturn(testRs);

    ServiceRs result = serviceService.getById(1L);

    assertNotNull(result);
    assertEquals("Ремонт", result.name());
  }

  @Test
  void getById_shouldThrowWhenNotFound() {
    when(serviceRepository.findById(99L)).thenReturn(Optional.empty());

    assertThrows(ResponseStatusException.class, () -> serviceService.getById(99L));
  }

  @Test
  void getAll_shouldReturnPaginatedResult() {
    Page<ServiceEntity> page = new PageImpl<>(List.of(testEntity));
    when(serviceRepository.findAll(any(Pageable.class))).thenReturn(page);
    when(serviceMapper.EntityToRs(testEntity)).thenReturn(testRs);

    Page<ServiceRs> result = serviceService.getAll(PageRequest.of(0, 10));

    assertEquals(1, result.getTotalElements());
  }

  @Test
  void update_shouldSaveUpdatedEntity() {
    when(serviceRepository.findById(1L)).thenReturn(Optional.of(testEntity));
    when(serviceRepository.save(any())).thenReturn(testEntity);
    when(serviceMapper.EntityToRs(any())).thenReturn(testRs);

    ServiceRs result = serviceService.update(1L, testRq);

    assertNotNull(result);
    verify(serviceRepository).save(any());
  }

  @Test
  void delete_shouldThrowWhenNotFound() {
    when(serviceRepository.existsById(99L)).thenReturn(false);

    assertThrows(ResponseStatusException.class, () -> serviceService.delete(99L));
    verify(serviceRepository, never()).deleteById(any());
  }

  @Test
  void delete_shouldSucceedWhenExists() {
    when(serviceRepository.existsById(1L)).thenReturn(true);

    serviceService.delete(1L);

    verify(serviceRepository).deleteById(1L);
  }
}
