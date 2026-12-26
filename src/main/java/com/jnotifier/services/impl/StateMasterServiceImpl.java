package com.jnotifier.services.impl;

import com.jnotifier.entity.StateMaster;
import com.jnotifier.exception.GenericException;
import com.jnotifier.payload.request.AddNewStateMasterRequest;
import com.jnotifier.payload.request.UpdateStateMasterRequest;
import com.jnotifier.payload.response.ApiResponse;
import com.jnotifier.payload.response.ServiceReply;
import com.jnotifier.repository.StateMasterRepository;
import com.jnotifier.services.IStateMasterService;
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
public class StateMasterServiceImpl implements IStateMasterService {

    private static final Pattern ALPHA_SPACE_PATTERN = Pattern.compile(AddNewStateMasterRequest.ALPHA_SPACE_REGEX);

    @Autowired
    private StateMasterRepository stateMasterRepository;

    private String validateAndTrimStateName(String rawStateName) {
        if (rawStateName == null || rawStateName.trim().isEmpty()) {
            throw new GenericException(ApiResponse.error("INVALID_STATE_NAME", "State name is required."));
        }
        String trimmed = rawStateName.trim();
        if (trimmed.length() > 48) {
            throw new GenericException(ApiResponse.error("INVALID_STATE_NAME", "State name cannot exceed 48 characters."));
        }
        if (!ALPHA_SPACE_PATTERN.matcher(trimmed).matches()) {
            throw new GenericException(ApiResponse.error("INVALID_STATE_NAME",
                    "State name can only contain letters, numbers, and spaces."));
        }
        return trimmed;
    }

    private String validateAndTrimCapitalCityName(String rawCapitalCityName) {
        if (rawCapitalCityName == null || rawCapitalCityName.trim().isEmpty()) {
            return null;
        }
        String trimmed = rawCapitalCityName.trim();
        if (trimmed.length() > 48) {
            throw new GenericException(ApiResponse.error("INVALID_CAPITAL_CITY_NAME",
                    "Capital city name cannot exceed 48 characters."));
        }
        if (!ALPHA_SPACE_PATTERN.matcher(trimmed).matches()) {
            throw new GenericException(ApiResponse.error("INVALID_CAPITAL_CITY_NAME",
                    "Capital city name can only contain letters, numbers, and spaces."));
        }
        return trimmed;
    }

    @Override
    public ServiceReply addNewState(AddNewStateMasterRequest request) {
        String stateName = validateAndTrimStateName(request.getStateName());
        String capitalCityName = validateAndTrimCapitalCityName(request.getCapitalCityName());
        boolean isActive = Optional.ofNullable(request.getIsActive()).orElse(true);
        boolean isDeleted = Optional.ofNullable(request.getIsDeleted()).orElse(false);

        StateMaster state = new StateMaster(stateName, capitalCityName, isActive, isDeleted);
        state = stateMasterRepository.save(state);

        Map<String, Object> map = new HashMap<>();
        map.put("message", "State added successfully");
        map.put("state", state);

        return new ServiceReply().build(HttpStatusCode.valueOf(201), map);
    }

    @Override
    public ServiceReply updateState(UpdateStateMasterRequest request) {
        StateMaster state = stateMasterRepository.findById(request.getStateId())
                .orElseThrow(() -> new GenericException(ApiResponse.error("INVALID_ID", "The provided ID is corrupted")));

        String stateName = validateAndTrimStateName(request.getStateName());
        String capitalCityName = validateAndTrimCapitalCityName(request.getCapitalCityName());

        state.setStateName(stateName);
        state.setCapitalCityName(capitalCityName);
        state.setIsActive(Optional.ofNullable(request.getIsActive()).orElse(state.getIsActive()));
        state.setIsDeleted(Optional.ofNullable(request.getIsDeleted()).orElse(state.getIsDeleted()));

        stateMasterRepository.save(state);
        return new ServiceReply().build(HttpStatusCode.valueOf(204));
    }

    @Override
    public ServiceReply listAllStates(int page, int size, String createdBy) {
        Map<String, Object> map = new HashMap<>();
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        Page<StateMaster> states = stateMasterRepository.findAllStatesByAdmin(createdBy, pageable);

        map.put("message", "States listed successfully");
        map.put("list", states);

        return new ServiceReply().build(HttpStatusCode.valueOf(200), map);
    }

    @Override
    public ServiceReply markStateAsArchived(Long stateId) {
        StateMaster state = stateMasterRepository.findById(stateId)
                .orElseThrow(() -> new GenericException(ApiResponse.error("INVALID_ID", "The provided ID is corrupted")));

        state.setIsActive(false);
        stateMasterRepository.save(state);

        return new ServiceReply().build(HttpStatusCode.valueOf(204));
    }

    @Override
    public ServiceReply markStateAsActive(Long stateId) {
        StateMaster state = stateMasterRepository.findById(stateId)
                .orElseThrow(() -> new GenericException(ApiResponse.error("INVALID_ID", "The provided ID is corrupted")));

        state.setIsActive(true);
        stateMasterRepository.save(state);

        return new ServiceReply().build(HttpStatusCode.valueOf(204));
    }

    @Override
    public ServiceReply markStateAsDeleted(Long stateId) {
        StateMaster state = stateMasterRepository.findById(stateId)
                .orElseThrow(() -> new GenericException(ApiResponse.error("INVALID_ID", "The provided ID is corrupted")));

        state.setIsDeleted(true);
        stateMasterRepository.save(state);

        return new ServiceReply().build(HttpStatusCode.valueOf(204));
    }
}
