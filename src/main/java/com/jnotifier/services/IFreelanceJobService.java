package com.jnotifier.services;

import com.jnotifier.payload.pojo.FreelanceJobPublicPojo;
import com.jnotifier.payload.request.BulkFreelanceJobRequest;
import com.jnotifier.payload.request.FreelanceJobRequest;
import com.jnotifier.payload.response.ServiceReply;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface IFreelanceJobService {
    ServiceReply createFreelanceJob(FreelanceJobRequest request);

    ServiceReply createBulkFreelanceJobs(List<FreelanceJobRequest> requests);

    ServiceReply createBulkFreelanceJobsWithFiles(List<BulkFreelanceJobRequest.BulkFreelanceJobItem> items, List<MultipartFile> descriptionFiles) throws IOException;

    ServiceReply updateFreelanceJob(Long id, FreelanceJobRequest request);

    ServiceReply listAdminFreelanceJobs(String createdBy, Pageable pageable);

    ServiceReply toggleFreelanceJobStatus(Long id, boolean isActive);

    ServiceReply deleteFreelanceJob(Long id);

    Page<FreelanceJobPublicPojo> findAllActivePublicFreelanceJobs(Pageable pageable);
}
