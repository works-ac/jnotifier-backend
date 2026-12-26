package com.jnotifier.services.impl;

import com.jnotifier.entity.Feedback;
import com.jnotifier.entity.User;
import com.jnotifier.exception.GenericException;
import com.jnotifier.payload.request.FeedbackRequest;
import com.jnotifier.payload.response.ApiResponse;
import com.jnotifier.payload.response.FeedbackResponse;
import com.jnotifier.payload.response.PaginatedResponse;
import com.jnotifier.payload.response.ServiceReply;
import com.jnotifier.repository.FeedbackRepository;
import com.jnotifier.repository.UserRepository;
import com.jnotifier.services.IFeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

@Service
public class FeedbackServiceImpl implements IFeedbackService {

    private static final Pattern FEEDBACK_PATTERN = Pattern.compile(FeedbackRequest.FEEDBACK_REGEX);

    @Autowired
    private FeedbackRepository feedbackRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    @Transactional
    public ServiceReply submitFeedback(FeedbackRequest request, String username) {
        if (request == null || request.getMessage() == null || request.getMessage().trim().isEmpty()) {
            throw new GenericException(ApiResponse.error("INVALID_FEEDBACK", "Feedback is required."));
        }

        String trimmedMessage = request.getMessage().trim();
        if (trimmedMessage.length() > 512) {
            throw new GenericException(ApiResponse.error("INVALID_FEEDBACK", "Feedback cannot exceed 512 characters."));
        }
        if (!FEEDBACK_PATTERN.matcher(trimmedMessage).matches()) {
            throw new GenericException(ApiResponse.error("INVALID_FEEDBACK",
                    "Only letters, numbers, spaces, and () . , / - _ # $ ₹ @ ' \" + * are allowed in feedback."));
        }

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new GenericException(ApiResponse.error("USER_NOT_FOUND", "User not found.")));

        String userRole = (user.getRole() != null && user.getRole().getName() != null)
                ? user.getRole().getName().name()
                : "ROLE_USER";

        Feedback feedback = new Feedback(user, userRole, trimmedMessage);
        Feedback saved = feedbackRepository.save(feedback);

        Map<String, Object> map = new HashMap<>();
        map.put("message", "Thank you for your feedback!");
        map.put("feedbackId", saved.getId());

        return new ServiceReply().build(HttpStatusCode.valueOf(201), map);
    }

    private FeedbackResponse toFeedbackResponse(Feedback f) {
        return new FeedbackResponse(
                f.getId(),
                f.getMessage(),
                f.getUserRole(),
                f.getUser() != null ? f.getUser().getFullname() : f.getCreatedBy(),
                f.getUser() != null ? f.getUser().getEmail() : null,
                f.isAbusive(),
                f.getCreatedAt()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public ServiceReply getAllFeedbacks(Pageable pageable) {
        Page<FeedbackResponse> feedbacks = feedbackRepository.findAllByOrderByCreatedAtDesc(pageable)
                .map(this::toFeedbackResponse);

        Map<String, Object> map = new HashMap<>();
        map.put("feedbacks", new PaginatedResponse<>(feedbacks));

        return new ServiceReply().build(HttpStatusCode.valueOf(200), map);
    }

    @Override
    @Transactional(readOnly = true)
    public ServiceReply getFeedbackById(Long id) {
        Feedback feedback = feedbackRepository.findById(id)
                .orElseThrow(() -> new GenericException(ApiResponse.error("FEEDBACK_NOT_FOUND", "Feedback not found.")));

        Map<String, Object> map = new HashMap<>();
        map.put("feedback", toFeedbackResponse(feedback));

        return new ServiceReply().build(HttpStatusCode.valueOf(200), map);
    }

    @Override
    @Transactional
    public ServiceReply markFeedbackAsAbusive(Long id) {
        Feedback feedback = feedbackRepository.findById(id)
                .orElseThrow(() -> new GenericException(ApiResponse.error("FEEDBACK_NOT_FOUND", "Feedback not found.")));

        if (feedback.isAbusive()) {
            throw new GenericException(ApiResponse.error("FEEDBACK_ALREADY_ABUSIVE",
                    "This feedback is already marked as abusive/offensive."));
        }

        feedback.setAbusive(true);
        Feedback saved = feedbackRepository.save(feedback);

        Map<String, Object> map = new HashMap<>();
        map.put("message", "Feedback marked as abusive/offensive.");
        map.put("feedback", toFeedbackResponse(saved));

        return new ServiceReply().build(HttpStatusCode.valueOf(200), map);
    }
}
