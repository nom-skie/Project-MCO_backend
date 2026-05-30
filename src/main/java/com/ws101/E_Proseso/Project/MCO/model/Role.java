package com.ws101.E_Proseso.Project.MCO.model;

/**
 * User roles in the E-Proseso system.
 * Maps from {@code ROLE_BADGES} in app.js: {@code { resident, staff, admin }}.
 *
 * <p>Spring Security uses the {@code ROLE_} prefix convention. Each constant stores
 * its raw name (e.g. {@code "RESIDENT"}) and {@link SecurityConfig} prepends
 * {@code "ROLE_"} when evaluating {@code hasRole()} checks.</p>
 */
public enum Role {
    RESIDENT,
    STAFF,
    ADMIN
}
