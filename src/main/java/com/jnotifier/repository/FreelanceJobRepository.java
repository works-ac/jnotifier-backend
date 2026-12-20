package com.jnotifier.repository;

import com.jnotifier.entity.FreelanceJob;
import com.jnotifier.payload.pojo.FreelanceJobPublicPojo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface FreelanceJobRepository extends JpaRepository<FreelanceJob, Long> {

    @Query("SELECT f FROM FreelanceJob f WHERE f.createdBy = :createdBy AND (f.isDeleted = false OR f.isDeleted IS NULL)")
    Page<FreelanceJob> findAllAdminFreelanceJobs(@Param("createdBy") String createdBy, Pageable pageable);

    @Query("SELECT NEW com.jnotifier.payload.pojo.FreelanceJobPublicPojo(f.id, f.title, f.description, f.tags, u.fullname, f.createdAt) " +
            "FROM FreelanceJob f INNER JOIN User u ON f.createdBy = u.username " +
            "WHERE f.isActive = true AND (f.isDeleted = false OR f.isDeleted IS NULL)")
    Page<FreelanceJobPublicPojo> findAllActivePublicFreelanceJobs(Pageable pageable);

    @Query("SELECT COUNT(f) FROM FreelanceJob f WHERE f.isDeleted = false OR f.isDeleted IS NULL")
    long countTotalFreelanceJobs();

    @Query("SELECT COUNT(f) FROM FreelanceJob f WHERE f.isActive = true AND (f.isDeleted = false OR f.isDeleted IS NULL)")
    long countActiveFreelanceJobs();

    @Query("SELECT COUNT(f) FROM FreelanceJob f WHERE f.isActive = false AND (f.isDeleted = false OR f.isDeleted IS NULL)")
    long countArchivedFreelanceJobs();
}
