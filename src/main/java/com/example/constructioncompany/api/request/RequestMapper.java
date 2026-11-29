package com.example.constructioncompany.api.request;

import com.example.constructioncompany.entity.RequestEntity;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.Mappings;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface RequestMapper {
  @Mappings({
    @Mapping(target = "id", ignore = true),
    @Mapping(target = "createdAt", ignore = true),
    @Mapping(target = "rejectionReason", ignore = true),
    @Mapping(target = "requestStatus", ignore = true),
    @Mapping(target = "user", ignore = true),
    @Mapping(target = "services", ignore = true),
    @Mapping(target = "project", ignore = true),
  })
  RequestEntity RqToEntity(RequestRq requestRq);

  @Mappings({
    @Mapping(target = "userId", source = "user.id"),
  })
  RequestRs EntityToRs(RequestEntity requestEntity);

  List<RequestRs> EntityListToRsList(List<RequestEntity> requestEntities);

  @Mappings({
    @Mapping(target = "id", ignore = true),
    @Mapping(target = "createdAt", ignore = true),
    @Mapping(target = "user", ignore = true),
    @Mapping(target = "services", ignore = true),
    @Mapping(target = "project", ignore = true),
  })
  RequestEntity UpdateRqToEntity(RequestRq requestRq, @MappingTarget RequestEntity entity);
}
