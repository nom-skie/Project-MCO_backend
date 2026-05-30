package com.ws101.E_Proseso.Project.MCO.repository;

import com.ws101.E_Proseso.Project.MCO.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

/**
 * Spring Data JPA repository for {@link User} entities.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Looks up a user account by email address.
     * Used by {@link CustomUserDetailsService} during authentication
     * and by {@link UserProfileService} for duplicate email detection.
     *
     * @param email the email address submitted via login.html ({@code #login-email})
     * @return an {@link Optional} containing the User if found
     */
    Optional<User> findByEmail(String email);

    /**
     * Checks whether an account with the given email already exists.
     * Prevents duplicate registrations before saving a new user.
     *
     * @param email the email address to check
     * @return {@code true} if an account with this email is already registered
     */
    boolean existsByEmail(String email);
}
