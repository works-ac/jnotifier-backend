package com.jnotifier.services;

import com.jnotifier.payload.request.AddNewStateMasterRequest;
import com.jnotifier.payload.request.UpdateStateMasterRequest;
import com.jnotifier.payload.response.ServiceReply;

public interface IStateMasterService {
    ServiceReply addNewState(AddNewStateMasterRequest request);

    ServiceReply updateState(UpdateStateMasterRequest request);

    ServiceReply listAllStates(int page, int size, String createdBy);

    ServiceReply markStateAsArchived(Long stateId);

    ServiceReply markStateAsActive(Long stateId);

    ServiceReply markStateAsDeleted(Long stateId);
}
