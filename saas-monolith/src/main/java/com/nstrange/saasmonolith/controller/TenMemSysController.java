//package com.nstrange.saasmonolith.controller;
//
//import com.nstrange.saasmonolith.dto.TenantMemberResponse;
//import com.nstrange.saasmonolith.service.TenantMemberService;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.http.ResponseEntity;
//import org.springframework.security.access.prepost.PreAuthorize;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.List;
//import java.util.UUID;
//
//@Slf4j
//@RestController
//@RequestMapping("/tenant-member/system")
//public class TenMemSysController {
//
//    private final TenantMemberService tenantMemberService;
//
//    public TenMemSysController(TenantMemberService tenantMemberService) {
//        this.tenantMemberService = tenantMemberService;
//    }
//
//    @GetMapping("/all")
//    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
//    public ResponseEntity<List<TenantMemberResponse>> getAllTenantMembers() {
//        return ResponseEntity.ok(tenantMemberService.getAll());
//    }
//
//    @GetMapping("/{id}")
//    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
//    public ResponseEntity<TenantMemberResponse> getTenantMember(@PathVariable UUID id) {
//        TenantMemberResponse response = tenantMemberService.getTenantMember(id);
//        if (response == null) {
//            return ResponseEntity.notFound().build();
//        }
//        return ResponseEntity.ok(response);
//    }
//
//    @DeleteMapping("/{id}")
//    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
//    public ResponseEntity<Void> deleteTenantMember(@PathVariable UUID id) {
//        tenantMemberService.deleteTenantMember(id);
//        return ResponseEntity.noContent().build();
//    }
//}
