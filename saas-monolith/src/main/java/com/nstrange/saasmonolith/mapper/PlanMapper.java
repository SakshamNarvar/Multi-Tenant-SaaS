package com.nstrange.saasmonolith.mapper;

import com.nstrange.saasmonolith.dto.PlanRequest;
import com.nstrange.saasmonolith.dto.PlanResponse;
import com.nstrange.saasmonolith.entity.Plan;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface PlanMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "isArchived", ignore = true)
    @Mapping(target = "tenant", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    Plan toEntity(PlanRequest request);

    @Mapping(target = "tenant", source = "tenant.id")
    PlanResponse toResponse(Plan plan);
}