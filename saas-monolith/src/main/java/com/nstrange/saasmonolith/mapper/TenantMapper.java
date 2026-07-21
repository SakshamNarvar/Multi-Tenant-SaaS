package com.nstrange.saasmonolith.mapper;

import com.nstrange.saasmonolith.dto.TenantCreateRequest;
import com.nstrange.saasmonolith.dto.TenantResponse;
import com.nstrange.saasmonolith.entity.Tenant;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.NullValuePropertyMappingStrategy;

//@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface TenantMapper {

//    @Mapping(target = "id", ignore = true)
//    @Mapping(target = "status", ignore = true)
//    @Mapping(target = "onboardingDate", ignore = true)
//    @Mapping(target = "logoUrl", ignore = true)
    Tenant toEntity(TenantCreateRequest request);

    TenantResponse toResponse(Tenant tenant);
}