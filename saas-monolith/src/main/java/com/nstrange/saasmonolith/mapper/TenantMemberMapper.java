package com.nstrange.saasmonolith.mapper;

import com.nstrange.saasmonolith.dto.TenantMemberCreateRequest;
import com.nstrange.saasmonolith.entity.TenantMember;
import org.mapstruct.Mapper;

@Mapper
public class TenantMemberMapper {

    public TenantMember toEntity(TenantMemberCreateRequest request) {
        TenantMember tenantMember = new TenantMember();
        tenantMember.setEmail(request.getEmail());
        tenantMember.setName(request.getName());
        tenantMember.setRole(request.getRole());
        return tenantMember;
    }
}
