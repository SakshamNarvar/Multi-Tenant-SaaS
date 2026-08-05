package com.nstrange.saasmonolith.entity;

public record MailUserDetailsEvent(AuthUser user, String tenantName) {
    public AuthUser getUser() {
        return user;
        }

    public String getTenantName() {
        return tenantName;
    }
}