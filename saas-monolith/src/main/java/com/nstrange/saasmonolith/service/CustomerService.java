package com.nstrange.saasmonolith.service;

import com.nstrange.saasmonolith.dto.CustomerRequest;
import com.nstrange.saasmonolith.dto.CustomerResponse;
import com.nstrange.saasmonolith.dto.CustomerUpdateRequest;
import com.nstrange.saasmonolith.entity.Customer;
import com.nstrange.saasmonolith.entity.CustomerType;
import com.nstrange.saasmonolith.entity.Tenant;
import com.nstrange.saasmonolith.repository.CustomerRepo;
import com.nstrange.saasmonolith.repository.TenantMemberRepo;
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
    private final TenantMemberRepo tenantMemberRepo;

    public CustomerService(
            CustomerRepo customerRepo,
            TenantRepo tenantRepo,
            TenantMemberRepo tenantMemberRepo
    ) {
        this.customerRepo = customerRepo;
        this.tenantRepo = tenantRepo;
        this.tenantMemberRepo = tenantMemberRepo;
    }

    public void createCustomer(CustomerRequest request) {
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
        customer.setIsActive(true);

        Customer savedCustomer = customerRepo.save(customer);
        log.info("Customer created with name: {}, ID: {}", savedCustomer.getName(), savedCustomer.getId());
    }

//    public CustomerResponse createTenantCustomer(UUID tenantId, CustomerRequest request) {
//        log.info("Creating customer for tenant ID: {}", tenantId);
//        Tenant tenant = tenantRepo.findById(tenantId)
//                .orElseThrow(() -> new IllegalArgumentException("Tenant not found"));
//
//        Customer customer = new Customer();
//        customer.setName(request.getName());
//        customer.setEmail(request.getEmail());
//        customer.setType(CustomerType.END_USER);
//        customer.setTenant(tenant);
//        customer.setIsActive(true);
//
//        Customer savedCustomer = customerRepo.save(customer);
//        log.info("Customer created with name: {}, email: {}, type: {}", savedCustomer.getName(), savedCustomer.getEmail(), savedCustomer.getType());
//        return mapToResponse(savedCustomer);
//    }

    public CustomerResponse createTenantCustomer(String tenantMemberEmail, CustomerRequest request) {
        UUID tenantId = tenantMemberRepo.extractTenantIdFromEmail(tenantMemberEmail);
        log.info("Creating customer for tenant ID: {}", tenantId);
        Tenant tenant = tenantRepo.findById(tenantId)
                .orElseThrow(() -> new IllegalArgumentException("Tenant not found"));

        Customer customer = new Customer();
        customer.setName(request.getName());
        customer.setEmail(request.getEmail());
        customer.setType(CustomerType.END_USER);
        customer.setTenant(tenant);
        customer.setIsActive(true);

        Customer savedCustomer = customerRepo.save(customer);
        log.info("Customer created with name: {}, email: {}, type: {}", savedCustomer.getName(), savedCustomer.getEmail(), savedCustomer.getType());
        return mapToResponse(savedCustomer);
    }

    public List<CustomerResponse> getAllCustomers() {
        log.info("Retrieving all customers");
        return customerRepo.findAll().stream()
                .map(this::mapToResponse)
                .toList();
    }

    public List<CustomerResponse> getPlatformCustomers() {
        log.info("Retrieving all platform customers");
        return customerRepo.findCustomersByType(CustomerType.PLATFORM_USER).stream()
                .map(this::mapToResponse)
                .toList();
    }

//    public List<CustomerResponse> getCustomersByTenant(UUID tenantId) {
//        log.info("Retrieving customers for tenant ID: {}", tenantId);
//        return customerRepo.findCustomersByTenant_Id(tenantId).stream()
//                .map(this::mapToResponse)
//                .toList();
//    }

    public List<CustomerResponse> getCustomersByTenant(String tenantMemberEmail) {
        UUID tenantId = tenantMemberRepo.extractTenantIdFromEmail(tenantMemberEmail);
        log.info("Retrieving customers for tenant ID: {}", tenantId);
        return customerRepo.findCustomersByTenant_Id(tenantId).stream()
                .map(this::mapToResponse)
                .toList();
    }

    public CustomerResponse getCustomer(UUID id) {
        log.info("Retrieving customer with ID: {}", id);
        return customerRepo.findById(id)
                .map(this::mapToResponse)
                .orElse(null);
    }

//    public CustomerResponse getCustomerByTenantAndId(UUID tenantId, UUID id) {
//        log.info("Retrieving customer with ID: {} for tenant ID: {}", id, tenantId);
//        Customer customer = customerRepo.findCustomerByTenant_IdAndId(tenantId, id);
//        log.info("Found customer: {}", customer);
//        return mapToResponse(customer);
//    }

    public CustomerResponse getCustomerByTenantAndId(String tenantMemberEmail, UUID id) {
        UUID tenantId = tenantMemberRepo.extractTenantIdFromEmail(tenantMemberEmail);
        log.info("Retrieving customer with ID: {} for tenant ID: {}", id, tenantId);
        Customer customer = customerRepo.findCustomerByTenant_IdAndId(tenantId, id);
        log.info("Found customer: {}", customer);
        return mapToResponse(customer);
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
        if (request.getType() != null) {
            customer.setType(request.getType());
        }
        if (request.getIsActive() != null) {
            customer.setIsActive(request.getIsActive());
        }
        if (request.getTenant() != null) {
            Tenant tenant = tenantRepo.findById(request.getTenant())
                    .orElseThrow(() -> new IllegalArgumentException("Tenant not found"));
            customer.setTenant(tenant);
        }
        Customer savedCustomer = customerRepo.save(customer);
        log.info("Customer with ID: {} updated successfully", id);
        return mapToResponse(savedCustomer);
    }

//    public CustomerResponse updateTenantCustomer(UUID tenantId, UUID customerId, CustomerUpdateRequest request) {
//        log.info("Updating customer with ID: {} for tenant ID: {}", customerId, tenantId);
//        if (!tenantRepo.existsById(tenantId)) {
//            throw new IllegalArgumentException("Tenant not found");
//        }
//        if (!customerRepo.existsById(customerId)) {
//            throw new IllegalArgumentException("Customer not found");
//        }
//        Customer customer = customerRepo.findCustomerByTenant_IdAndId(tenantId, customerId);
//        if (customer == null) {
//            throw new IllegalArgumentException("Customer not found for the given tenant");
//        }
//        if (request.getName() != null) {
//            customer.setName(request.getName());
//        }
//
//        if (request.getEmail() != null) {
//            customer.setEmail(request.getEmail());
//        }
//
//        Customer savedCustomer = customerRepo.save(customer);
//        log.info("Customer with ID: {} updated successfully", customerId);
//        return mapToResponse(savedCustomer);
//    }

    public CustomerResponse updateTenantCustomer(String tenantMemberEmail, UUID customerId, CustomerUpdateRequest request) {
        UUID tenantId = tenantMemberRepo.extractTenantIdFromEmail(tenantMemberEmail);
        if (!customerRepo.existsById(customerId)) {
            throw new IllegalArgumentException("Customer not found");
        }
        Customer customer = customerRepo.findCustomerByTenant_IdAndId(tenantId, customerId);
        if (customer == null) {
            throw new IllegalArgumentException("Customer not found for the given tenant");
        }
        if (request.getName() != null) {
            customer.setName(request.getName());
        }

        if (request.getEmail() != null) {
            customer.setEmail(request.getEmail());
        }

        Customer savedCustomer = customerRepo.save(customer);
        log.info("Customer with ID: {} updated successfully", customerId);
        return mapToResponse(savedCustomer);
    }

//    public CustomerResponse archiveTenantCustomer(UUID tenantId, UUID customerId) {
//        log.info("Archiving customer with ID: {} for tenant ID: {}", customerId, tenantId);
//        if (!tenantRepo.existsById(tenantId)) {
//            throw new IllegalArgumentException("Tenant not found");
//        }
//        if (!customerRepo.existsById(customerId)) {
//            throw new IllegalArgumentException("Customer not found");
//        }
//        Customer customer = customerRepo.findCustomerByTenant_IdAndId(tenantId, customerId);
//        if (customer == null) {
//            throw new IllegalArgumentException("Customer not found for the given tenant");
//        }
//        customer.setIsActive(false);
//        Customer savedCustomer = customerRepo.save(customer);
//        log.info("Customer with ID: {} archived successfully", customerId);
//        return mapToResponse(savedCustomer);
//    }

    public CustomerResponse archiveTenantCustomer(String tenantMemberEmail, UUID customerId) {
        UUID tenantId = tenantMemberRepo.extractTenantIdFromEmail(tenantMemberEmail);
        log.info("Archiving customer with ID: {} for tenant ID: {}", customerId, tenantId);
        if (!customerRepo.existsById(customerId)) {
            throw new IllegalArgumentException("Customer not found");
        }
        Customer customer = customerRepo.findCustomerByTenant_IdAndId(tenantId, customerId);
        if (customer == null) {
            throw new IllegalArgumentException("Customer not found for the given tenant");
        }
        customer.setIsActive(false);
        Customer savedCustomer = customerRepo.save(customer);
        log.info("Customer with ID: {} archived successfully", customerId);
        return mapToResponse(savedCustomer);
    }

    public void deleteCustomer(UUID id) {
        log.info("Deleting customer with ID: {}", id);
        customerRepo.deleteById(id);
    }

    private CustomerResponse mapToResponse(Customer customer) {
        CustomerResponse response = new CustomerResponse();
        response.setId(customer.getId());
        response.setName(customer.getName());
        response.setEmail(customer.getEmail());
        response.setTenant(customer.getTenant().getId());
        response.setType(customer.getType());
        response.setIsActive(customer.getIsActive());
        return response;
    }
}