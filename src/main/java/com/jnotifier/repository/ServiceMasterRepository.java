package com.jnotifier.repository;

import com.jnotifier.entity.ServiceMaster;
import com.jnotifier.helpers.query.ServiceMasterQueries;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ServiceMasterRepository extends JpaRepository<ServiceMaster, Long> {
    @Query(ServiceMasterQueries.GET_ALL_SERVICES_BY_ADMIN)
    Page<ServiceMaster> findAllServicesByAdmin(@Param("createdBy") String createdBy, Pageable pageable);

    @Query(ServiceMasterQueries.GET_ALL_SERVICES_PUBLIC)
    List<ServiceMaster> findAllServicesPublic();
}
