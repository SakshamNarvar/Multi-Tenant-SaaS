package com.nstrange.saasmonolith.mapper;

import com.nstrange.saasmonolith.dto.TenantCreateRequest;
import com.nstrange.saasmonolith.dto.TenantResponse;
import com.nstrange.saasmonolith.entity.Tenant;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface TenantMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "onboardingDate", ignore = true)
    @Mapping(target = "logoUrl", ignore = true)
    @Mapping(target = "isDeleted", ignore = true)
    Tenant toEntity(TenantCreateRequest request);

    TenantResponse toResponse(Tenant tenant);
}

