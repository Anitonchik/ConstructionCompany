package com.example.constructioncompany.api.service;

import com.example.constructioncompany.entity.ServiceEntity;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.Mappings;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ServiceMapper {
  @Mappings({
    @Mapping(target = "id", ignore = true),
    @Mapping(target = "createdAt", ignore = true),
  })
  ServiceEntity RqToEntity(ServiceRq serviceRq);

  ServiceRs EntityToRs(ServiceEntity serviceEntity);

  List<ServiceRs> EntityListToRsList(List<ServiceEntity> serviceEntities);

  @Mappings({
    @Mapping(target = "id", ignore = true),
    @Mapping(target = "createdAt", ignore = true),
  })
  ServiceEntity UpdateRqToEntity(ServiceRq serviceRq, @MappingTarget ServiceEntity entity);
}
