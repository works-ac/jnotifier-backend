package com.jnotifier.services;

import com.jnotifier.payload.request.AddNewServiceMasterRequest;
import com.jnotifier.payload.request.UpdateServiceMasterRequest;
import com.jnotifier.payload.response.ServiceReply;

public interface IServiceMasterService {
    ServiceReply addNewService(AddNewServiceMasterRequest request);

    ServiceReply updateService(UpdateServiceMasterRequest request);

    ServiceReply listAllServices(int page, int size, String createdBy);

    ServiceReply markServiceAsArchived(Long serviceId);

    ServiceReply markServiceAsActive(Long serviceId);

    ServiceReply markServiceAsDeleted(Long serviceId);
}
