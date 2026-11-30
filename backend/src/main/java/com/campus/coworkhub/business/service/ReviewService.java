package com.campus.coworkhub.business.service;

import com.campus.coworkhub.business.dto.review.CalificacionRequest;
import com.campus.coworkhub.business.dto.review.CalificacionResponse;
import com.campus.coworkhub.business.dto.review.ResumenCalificacionesResponse;

import java.util.List;

public interface ReviewService {
    CalificacionResponse create(Long bookingId, CalificacionRequest request);
    List<CalificacionResponse> findByRoom(Long roomId);
    ResumenCalificacionesResponse summaryByRoom(Long roomId);
}
