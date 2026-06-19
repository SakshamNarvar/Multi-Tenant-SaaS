package com.nstrange.saasmonolith.service;

import com.nstrange.saasmonolith.dto.CustomerRequest;
import com.nstrange.saasmonolith.dto.CustomerResponse;
//import com.nstrange.saasmonolith.dto.CustomerUpdateRequest;
import com.nstrange.saasmonolith.entity.Customer;
//import com.nstrange.saasmonolith.entity.CustomerType;
import com.nstrange.saasmonolith.entity.Tenant;
import com.nstrange.saasmonolith.repository.CustomerRepo;
import com.nstrange.saasmonolith.repository.TenantRepo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class CustomerService {

    private final CustomerRepo customerRepo;
    private final TenantRepo tenantRepo;

    public CustomerService(CustomerRepo customerRepo, TenantRepo tenantRepo) {
        this.customerRepo = customerRepo;
        this.tenantRepo = tenantRepo;
    }

    public CustomerResponse createCustomer(CustomerRequest request) {
        Customer customer = new Customer();
        customer.setName(request.getName());
        customer.setEmail(request.getEmail());
        customer.setType(request.getType());

        log.info("Checking valid tenant ID for customer");
        if (request.getTenant() != null) {
            Tenant tenant = tenantRepo.findById(request.getTenant())
                    .orElseThrow(() -> new IllegalArgumentException("Tenant not found"));
            customer.setTenant(tenant);
        }
        log.info("Tenant ID valid for customer");

        Customer savedCustomer = customerRepo.save(customer);
        log.info("Customer created with name: {}, ID: {}", savedCustomer.getName(), savedCustomer.getId());
        return mapToResponse(savedCustomer);
    }

    public List<CustomerResponse> getAllCustomers() {
        return customerRepo.findAll().stream()
                .map(this::mapToResponse)
                .toList();
    }

    public List<CustomerResponse> getCustomersByTenant(UUID tenantId) {
        return customerRepo.findCustomersByTenant_Id(tenantId).stream()
                .map(this::mapToResponse)
                .toList();
    }

    public CustomerResponse getCustomer(UUID id) {
        return customerRepo.findById(id)
                .map(this::mapToResponse)
                .orElse(null);
    }

    public CustomerResponse updateCustomer(UUID id, CustomerRequest request) {
        Customer customer = customerRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found"));

        if (request.getName() != null) {
            customer.setName(request.getName());
        }

        if (request.getEmail() != null) {
            customer.setEmail(request.getEmail());
        }

        if (request.getTenant() != null) {
            Tenant tenant = tenantRepo.findById(request.getTenant())
                    .orElseThrow(() -> new IllegalArgumentException("Tenant not found"));
            customer.setTenant(tenant);
        }

        Customer savedCustomer = customerRepo.save(customer);
        return mapToResponse(savedCustomer);
    }

    public void deleteCustomer(UUID id) {
        customerRepo.deleteById(id);
    }

    private CustomerResponse mapToResponse(Customer customer) {
        CustomerResponse response = new CustomerResponse();
        response.setId(customer.getId());
        response.setName(customer.getName());
        response.setEmail(customer.getEmail());
        response.setTenant(customer.getTenant().getId());
        response.setType(customer.getType());
        return response;
    }
}

