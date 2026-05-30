package com.ws101.E_Proseso.Project.MCO.model;

import com.ws101.E_Proseso.Project.MCO.config.SecurityConfig;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.security.core.*;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import java.time.LocalDateTime;
import java.util.*;

/**
 * JPA Entity representing a registered E-Proseso user.
 *
 * <p>Maps from the registration form in register.html:
 * {@code #fname}, {@code #lname}, {@code #reg-email}, {@code #reg-phone}, {@code #reg-password}.</p>
 *
 * <p>Implements Spring Security's {@link UserDetails} so this entity is passed directly
 * into the authentication pipeline — no separate security DTO is required.</p>
 *
 * @see com.ws101.E_Proseso.Project.MCO.service.CustomUserDetailsService
 */
@Entity
@Table(
        name = "users",
        uniqueConstraints = {
                // Enforce one account per email address at the database level.
                @UniqueConstraint(columnNames = "email", name = "uq_users_email")
        }
)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class User implements UserDetails {

    /** Auto-incremented surrogate primary key. Internal only — never exposed to the frontend. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Given name. Sourced from register.html {@code #fname} and profile.html {@code #p-fname}.
     */
    @NotBlank(message = "First name is required.")
    @Size(min = 2, max = 60, message = "First name must be 2–60 characters.")
    @Column(name = "first_name", nullable = false, length = 60)
    private String firstName;

    /**
     * Family name. Sourced from register.html {@code #lname} and profile.html {@code #p-lname}.
     */
    @NotBlank(message = "Last name is required.")
    @Size(min = 2, max = 60, message = "Last name must be 2–60 characters.")
    @Column(name = "last_name", nullable = false, length = 60)
    private String lastName;

    /**
     * Email address — unique, used as the login credential.
     * The {@code @Email} constraint enforces RFC-5322 format;
     * the database unique constraint prevents duplicate registrations.
     */
    @NotBlank(message = "Email is required.")
    @Email(message = "Please provide a valid email address.")
    @Column(nullable = false, length = 100)
    private String email;

    /**
     * Philippine mobile number.
     * Pattern enforces the {@code 09XXXXXXXXX} format shown in profile.html.
     */
    @Pattern(
            regexp = "^09\\d{9}$",
            message = "Phone number must be in 09XXXXXXXXX format."
    )
    @Column(length = 15)
    private String phone;

    /**
     * BCrypt-hashed password. Never stored in plain text and never returned in any API response.
     * See {@link SecurityConfig#passwordEncoder()}.
     */
    @NotBlank
    @Column(nullable = false)
    private String password;

    /**
     * User role — controls which Spring Security authorities are granted.
     * Stored as a String for schema safety. New registrations default to RESIDENT.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private Role role = Role.RESIDENT;

    /**
     * Soft-delete / deactivation flag.
     * When {@code false}, the user cannot log in ({@link UserDetails#isEnabled()} returns {@code false}).
     */
    @Column(nullable = false)
    @Builder.Default
    private boolean active = true;

    /** Audit timestamp — set automatically on first persist. */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    private void prePersist() {
        this.createdAt = LocalDateTime.now();
    }

    // ── Spring Security UserDetails contract ─────────────────────────────────

    /**
     * Returns a single-element list containing the user's role as a
     * {@link GrantedAuthority} with the {@code "ROLE_"} prefix Spring Security expects.
     * e.g. {@link Role#ADMIN} → {@code "ROLE_ADMIN"}.
     *
     * <p>{@link SecurityConfig} uses {@code hasRole("ADMIN")} which internally checks
     * for {@code "ROLE_ADMIN"} — this method provides that mapping.</p>
     *
     * @return a list containing one {@link SimpleGrantedAuthority}
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    /**
     * Returns the email address as the Spring Security username identifier.
     *
     * @return the user's email address
     */
    @Override
    public String getUsername() { return email; }

    @Override public boolean isAccountNonExpired()     { return true;   }
    @Override public boolean isAccountNonLocked()      { return true;   }
    @Override public boolean isCredentialsNonExpired() { return true;   }

    /**
     * Returns {@code false} for deactivated accounts, preventing login.
     *
     * @return {@code true} if the account is active; {@code false} if deactivated by an admin
     */
    @Override public boolean isEnabled() { return active; }
}
