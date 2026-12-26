package com.jnotifier.repository;

import com.jnotifier.entity.ExistingJobUpdate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExistingJobUpdateRepository extends JpaRepository<ExistingJobUpdate, Long> {
    List<ExistingJobUpdate> findByApplicationIdAndIsDeletedFalseOrderByCreatedAtAsc(Long applicationId);

    List<ExistingJobUpdate> findByApplicationIdAndIsDeletedFalseAndIsActiveTrueOrderByCreatedAtAsc(Long applicationId);
}
