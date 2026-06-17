package com.nstrange.saasmonolith.mapper;

import com.nstrange.saasmonolith.dto.InvoiceRequest;
import com.nstrange.saasmonolith.dto.InvoiceResponse;
import com.nstrange.saasmonolith.entity.Invoice;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface InvoiceMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "attemptCount", ignore = true)
    @Mapping(target = "customer.id", source = "customer")
    @Mapping(target = "subscription.id", source = "subscription")
    Invoice toEntity(InvoiceRequest request);

    @Mapping(target = "customer", source = "customer.id")
    @Mapping(target = "subscription", source = "subscription.id")
    InvoiceResponse toResponse(Invoice invoice);


}
