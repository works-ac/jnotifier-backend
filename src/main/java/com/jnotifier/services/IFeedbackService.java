package com.jnotifier.services;

import com.jnotifier.payload.request.FeedbackRequest;
import com.jnotifier.payload.response.ServiceReply;
import org.springframework.data.domain.Pageable;

public interface IFeedbackService {
    ServiceReply submitFeedback(FeedbackRequest request, String username);

    ServiceReply getAllFeedbacks(Pageable pageable);

    ServiceReply getFeedbackById(Long id);

    ServiceReply markFeedbackAsAbusive(Long id);
}
