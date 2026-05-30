package com.ws101.E_Proseso.Project.MCO.repository;

import com.ws101.E_Proseso.Project.MCO.model.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.*;

/**
 * Spring Data JPA repository for {@link DocumentRequest} entities.
 */
@Repository
public interface DocumentRequestRepository extends JpaRepository<DocumentRequest, Long> {

    /**
     * Finds a single request by its public reference code.
     * Used by residents on request-detail.html to look up their request.
     *
     * @param referenceCode the reference code in format {@code EP-2026-XXXX}
     * @return an {@link Optional} containing the request if found
     */
    Optional<DocumentRequest> findByReferenceCode(String referenceCode);

    /**
     * Returns all requests submitted by a specific resident, newest first.
     * Feeds the list on my-requests.html.
     *
     * @param userId the resident's primary key
     * @return a list of the resident's document requests ordered by {@code createdAt} descending
     */
    List<DocumentRequest> findByRequestedByIdOrderByCreatedAtDesc(Long userId);

    /**
     * Returns all requests filtered by status, ordered by creation date ascending.
     * Feeds the tabular views inside admin-requests.html filter tabs.
     *
     * @param status the {@link RequestStatus} to filter by
     * @return a filtered list of document requests
     */
    List<DocumentRequest> findByStatusOrderByCreatedAtAsc(RequestStatus status);

    /**
     * Returns all requests ordered by creation date descending.
     *
     * @return all document requests, newest first
     */
    List<DocumentRequest> findAllByOrderByCreatedAtDesc();

    /**
     * Counts requests created within a specific calendar year.
     * Used by the reference code generator to maintain the sequential
     * {@code EP-YYYY-XXXX} numbering format.
     *
     * @param year the four-digit calendar year
     * @return the number of requests created in that year
     */
    @Query("SELECT COUNT(d) FROM DocumentRequest d WHERE FUNCTION('YEAR', d.createdAt) = :year")
    long countRequestsForYear(@Param("year") int year);
}
