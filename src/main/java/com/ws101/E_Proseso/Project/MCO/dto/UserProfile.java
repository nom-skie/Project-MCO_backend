package com.ws101.E_Proseso.Project.MCO.dto;

/**
 * Response record for {@code GET /api/users/me}.
 * Feeds profile.html {@code loadProfile()} — populates
 * {@code #p-fname}, {@code #p-lname}, {@code #p-email}, {@code #p-phone}.
 *
 * @param id        internal primary key
 * @param firstName given name
 * @param lastName  family name
 * @param email     registered email address
 * @param phone     Philippine mobile number
 * @param role      one of {@code "RESIDENT"}, {@code "STAFF"}, {@code "ADMIN"}
 */
public record UserProfile(Long id, String firstName, String lastName,
                          String email, String phone, String role) {}
