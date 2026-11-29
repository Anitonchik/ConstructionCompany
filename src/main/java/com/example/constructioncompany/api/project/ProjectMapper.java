package com.example.constructioncompany.api.project;

import com.example.constructioncompany.entity.ProjectEntity;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.Mappings;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ProjectMapper {
  @Mappings({
    @Mapping(target = "id", ignore = true),
    @Mapping(target = "request", ignore = true),
  })
  ProjectEntity RqToEntity(ProjectRq projectRq);

  @Mappings({
    @Mapping(target = "requestId", source = "request.id"),
  })
  ProjectRs EntityToRs(ProjectEntity projectEntity);

  List<ProjectRs> EntityListToRsList(List<ProjectEntity> projectEntities);

  @Mappings({
    @Mapping(target = "id", ignore = true),
    @Mapping(target = "request", ignore = true),
  })
  ProjectEntity UpdateRqToEntity(ProjectRq projectRq, @MappingTarget ProjectEntity entity);
}
