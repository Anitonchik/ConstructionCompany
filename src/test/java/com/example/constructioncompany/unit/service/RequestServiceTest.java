package com.example.constructioncompany.unit.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
import com.example.constructioncompany.service.RequestService;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class RequestServiceTest {

  @Mock private RequestRepository requestRepository;

  @Mock private UserRepository userRepository;

  @Mock private ServiceRepository serviceRepository;

  @Mock private ProjectRepository projectRepository;

  @Mock private RequestMapper requestMapper;

  @InjectMocks private RequestService requestService;

  private RequestEntity testRequest;
  private UserEntity testUser;
  private RequestRq testRq;
  private RequestRs testRs;

  @BeforeEach
  void setUp() {
    testUser = new UserEntity();
    testUser.setId(1L);
    testUser.setEmail("customer@example.com");

    testRequest = new RequestEntity();
    testRequest.setId(1L);
    testRequest.setName("Ремонт квартиры");
    testRequest.setRequestStatus(RequestStatus.PENDING);
    testRequest.setCreatedAt(LocalDateTime.now());

    testRq = new RequestRq(1L, "Ремонт квартиры", "Описание", List.of(1L, 2L));
    testRs =
        new RequestRs(
            1L,
            1L,
            "Ремонт квартиры",
            "Описание",
            LocalDateTime.now(),
            null,
            RequestStatus.PENDING,
            List.of());
  }

  @Test
  void create_shouldSaveRequestWithPendingStatus() {
    when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
    when(serviceRepository.findAllById(List.of(1L, 2L)))
        .thenReturn(List.of(new ServiceEntity(), new ServiceEntity()));
    when(requestMapper.RqToEntity(any())).thenReturn(testRequest);
    when(requestRepository.save(any())).thenReturn(testRequest);
    when(requestMapper.EntityToRs(any())).thenReturn(testRs);

    RequestRs result = requestService.create(testRq);

    assertNotNull(result);
    assertEquals(RequestStatus.PENDING, testRequest.getRequestStatus());
    verify(requestRepository).save(any());
  }

  @Test
  void approve_shouldChangeStatusToApproved() {
    when(requestRepository.findById(1L)).thenReturn(Optional.of(testRequest));
    when(requestRepository.save(any())).thenReturn(testRequest);
    when(requestMapper.EntityToRs(any())).thenReturn(testRs);

    RequestRs result = requestService.approve(1L);

    assertEquals(RequestStatus.APPROVED, testRequest.getRequestStatus());
  }

  @Test
  void approve_shouldThrowWhenNotPending() {
    testRequest.setRequestStatus(RequestStatus.APPROVED);
    when(requestRepository.findById(1L)).thenReturn(Optional.of(testRequest));
    assertThrows(ResponseStatusException.class, () -> requestService.approve(1L));
  }

  @Test
  void reject_shouldSetRejectionReason() {
    when(requestRepository.findById(1L)).thenReturn(Optional.of(testRequest));
    when(requestRepository.save(any())).thenReturn(testRequest);
    when(requestMapper.EntityToRs(any())).thenReturn(testRs);

    RequestRs result = requestService.reject(1L, "Дорого");

    assertEquals(RequestStatus.REJECTED, testRequest.getRequestStatus());
    assertEquals("Дорого", testRequest.getRejectionReason());
  }

  @Test
  void reject_shouldThrowWhenReasonBlank() {

    assertThrows(ResponseStatusException.class, () -> requestService.reject(1L, "  "));
  }
}
