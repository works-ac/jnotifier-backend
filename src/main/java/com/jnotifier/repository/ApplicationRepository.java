package com.jnotifier.repository;

import java.time.LocalDate;
import java.util.List;

import com.jnotifier.helpers.query.ApplicationQueries;
import com.jnotifier.payload.pojo.JobsListingsPojo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.jnotifier.entity.Application;

@Repository
public interface ApplicationRepository extends JpaRepository<Application, Long> {
    @Query("SELECT a FROM Application a WHERE a.status = true AND (a.isDeleted = false OR a.isDeleted IS NULL)")
    List<Application> findByStatusTrue();

    @Query("SELECT a FROM Application a WHERE a.status = true AND (a.isDeleted = false OR a.isDeleted IS NULL)")
    Page<Application> findByStatusTrue(Pageable pageable);

    @Query("SELECT a FROM Application a WHERE a.createdBy = :createdBy AND (a.isDeleted = false OR a.isDeleted IS NULL)")
    Page<Application> findByCreatedBy(@Param("createdBy") String createdBy, Pageable pageable);

    @Query("SELECT a FROM Application a WHERE a.isDeleted = false OR a.isDeleted IS NULL")
    Page<Application> findAllNotDeleted(Pageable pageable);

    @Query(ApplicationQueries.GET_ALL_ARCHIVED_PUBLIC_JOBS)
    Page<Application> findAllArchivedPublicApplications(Pageable pageable);

    @Query(ApplicationQueries.GET_ALL_JOB_LISTING_DETAILS_PUBLIC)
    Page<JobsListingsPojo> findAllJobListingsDetails(@Param("status") Boolean status, Pageable pageable);

    @Query(ApplicationQueries.GET_ALL_JOB_LISTINGS_BY_SEARCH_CRITERIA)
    Page<JobsListingsPojo> findAllJobListingsBySearchCriteria(
            @Param("status") Boolean status,
            @Param("tags") String tags,
            @Param("applicationId") String applicationId,
            Pageable pageable);

    @Query("SELECT COUNT(a) FROM Application a WHERE a.status = false AND (a.isDeleted = false OR a.isDeleted IS NULL)")
    long countByStatusFalse();

    @Query("SELECT a FROM Application a WHERE a.status = true AND (a.isDeleted = false OR a.isDeleted IS NULL) AND a.applicationEndDate < :today AND a.applicationEndDate < :cutoffDate")
    List<Application> findActiveExpiredJobsForSoftDelete(@Param("today") LocalDate today, @Param("cutoffDate") LocalDate cutoffDate);
}
