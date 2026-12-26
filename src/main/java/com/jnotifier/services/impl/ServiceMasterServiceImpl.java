package com.jnotifier.services.impl;

import com.jnotifier.entity.ServiceMaster;
import com.jnotifier.exception.GenericException;
import com.jnotifier.payload.request.AddNewServiceMasterRequest;
import com.jnotifier.payload.request.UpdateServiceMasterRequest;
import com.jnotifier.payload.response.ApiResponse;
import com.jnotifier.payload.response.ServiceReply;
import com.jnotifier.repository.ServiceMasterRepository;
import com.jnotifier.services.IServiceMasterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

@Service
public class ServiceMasterServiceImpl implements IServiceMasterService {

    private static final Pattern SERVICE_NAME_PATTERN = Pattern.compile(AddNewServiceMasterRequest.SERVICE_NAME_REGEX);
    private static final Pattern SHORT_DESC_PATTERN = Pattern.compile(AddNewServiceMasterRequest.SHORT_DESC_REGEX);

    @Autowired
    private ServiceMasterRepository serviceMasterRepository;

    private String validateAndTrimServiceName(String rawServiceName) {
        if (rawServiceName == null || rawServiceName.trim().isEmpty()) {
            throw new GenericException(ApiResponse.error("INVALID_SERVICE_NAME", "Service name is required."));
        }
        String trimmed = rawServiceName.trim();
        if (trimmed.length() > 64) {
            throw new GenericException(ApiResponse.error("INVALID_SERVICE_NAME", "Service name cannot exceed 64 characters."));
        }
        if (!SERVICE_NAME_PATTERN.matcher(trimmed).matches()) {
            throw new GenericException(ApiResponse.error("INVALID_SERVICE_NAME",
                    "Service name can only contain letters, numbers, spaces, parentheses (), commas (,), hyphens (-), and forward slashes (/)."));
        }
        return trimmed;
    }

    private String validateAndTrimShortDescription(String rawShortDescription) {
        if (rawShortDescription == null || rawShortDescription.trim().isEmpty()) {
            return null;
        }
        String trimmed = rawShortDescription.trim();
        if (trimmed.length() > 128) {
            throw new GenericException(ApiResponse.error("INVALID_SHORT_DESCRIPTION",
                    "Short description cannot exceed 128 characters."));
        }
        if (!SHORT_DESC_PATTERN.matcher(trimmed).matches()) {
            throw new GenericException(ApiResponse.error("INVALID_SHORT_DESCRIPTION",
                    "Short description can only contain letters, numbers, spaces, parentheses (), commas (,), hyphens (-), forward slashes (/), apostrophes ('), periods (.), and ampersands (&)."));
        }
        return trimmed;
    }

    @Override
    public ServiceReply addNewService(AddNewServiceMasterRequest request) {
        String serviceName = validateAndTrimServiceName(request.getServiceName());
        String shortDescription = validateAndTrimShortDescription(request.getShortDescription());

        ServiceMaster service = new ServiceMaster(serviceName, shortDescription);
        service = serviceMasterRepository.save(service);

        Map<String, Object> map = new HashMap<>();
        map.put("message", "Service added successfully");
        map.put("service", service);

        return new ServiceReply().build(HttpStatusCode.valueOf(201), map);
    }

    @Override
    public ServiceReply updateService(UpdateServiceMasterRequest request) {
        ServiceMaster service = serviceMasterRepository.findById(request.getServiceId())
                .orElseThrow(() -> new GenericException(ApiResponse.error("INVALID_ID", "The provided ID is corrupted")));

        String serviceName = validateAndTrimServiceName(request.getServiceName());
        String shortDescription = validateAndTrimShortDescription(request.getShortDescription());

        service.setServiceName(serviceName);
        service.setShortDescription(shortDescription);
        service.setIsActive(Optional.ofNullable(request.getIsActive()).orElse(service.getIsActive()));
        service.setIsDeleted(Optional.ofNullable(request.getIsDeleted()).orElse(service.getIsDeleted()));

        serviceMasterRepository.save(service);
        return new ServiceReply().build(HttpStatusCode.valueOf(204));
    }

    @Override
    public ServiceReply listAllServices(int page, int size, String createdBy) {
        Map<String, Object> map = new HashMap<>();
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        Page<ServiceMaster> services = serviceMasterRepository.findAllServicesByAdmin(createdBy, pageable);

        map.put("message", "Services listed successfully");
        map.put("list", services);

        return new ServiceReply().build(HttpStatusCode.valueOf(200), map);
    }

    @Override
    public ServiceReply markServiceAsArchived(Long serviceId) {
        ServiceMaster service = serviceMasterRepository.findById(serviceId)
                .orElseThrow(() -> new GenericException(ApiResponse.error("INVALID_ID", "The provided ID is corrupted")));

        service.setIsActive(false);
        serviceMasterRepository.save(service);

        return new ServiceReply().build(HttpStatusCode.valueOf(204));
    }

    @Override
    public ServiceReply markServiceAsActive(Long serviceId) {
        ServiceMaster service = serviceMasterRepository.findById(serviceId)
                .orElseThrow(() -> new GenericException(ApiResponse.error("INVALID_ID", "The provided ID is corrupted")));

        service.setIsActive(true);
        serviceMasterRepository.save(service);

        return new ServiceReply().build(HttpStatusCode.valueOf(204));
    }

    @Override
    public ServiceReply markServiceAsDeleted(Long serviceId) {
        ServiceMaster service = serviceMasterRepository.findById(serviceId)
                .orElseThrow(() -> new GenericException(ApiResponse.error("INVALID_ID", "The provided ID is corrupted")));

        service.setIsDeleted(true);
        serviceMasterRepository.save(service);

        return new ServiceReply().build(HttpStatusCode.valueOf(204));
    }
}
