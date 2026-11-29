package com.example.constructioncompany.api.user;

import com.example.constructioncompany.entity.UserEntity;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.Mappings;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface UserMapper {
  @Mappings({
    @Mapping(target = "id", ignore = true),
  })
  UserEntity RqToEntity(UserRq userRq);

  UserRs EntityToRs(UserEntity userEntity);

  List<UserRs> EntityListToRsList(List<UserEntity> userEntities);

  @Mappings({
    @Mapping(target = "id", ignore = true),
    @Mapping(target = "password", ignore = true),
  })
  UserEntity UpdateRqToEntity(UserRq userRq, @MappingTarget UserEntity entity);
}
