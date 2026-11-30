package com.campus.coworkhub.business.service.impl;

import com.campus.coworkhub.business.dto.review.CalificacionRequest;
import com.campus.coworkhub.business.dto.review.CalificacionResponse;
import com.campus.coworkhub.business.dto.review.ResumenCalificacionesResponse;
import com.campus.coworkhub.business.exception.BusinessRuleException;
import com.campus.coworkhub.business.exception.BusinessRules;
import com.campus.coworkhub.business.exception.ResourceNotFoundException;
import com.campus.coworkhub.business.mapper.DtoMapper;
import com.campus.coworkhub.business.service.ReviewService;
import com.campus.coworkhub.persistence.entity.Booking;
import com.campus.coworkhub.persistence.entity.BookingStatus;
import com.campus.coworkhub.persistence.entity.Review;
import com.campus.coworkhub.persistence.repository.BookingRepository;
import com.campus.coworkhub.persistence.repository.ReviewRepository;
import com.campus.coworkhub.persistence.repository.RoomRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;
    private final Clock clock;

    public ReviewServiceImpl(ReviewRepository reviewRepository, BookingRepository bookingRepository,
                             RoomRepository roomRepository, Clock clock) {
        this.reviewRepository = reviewRepository;
        this.bookingRepository = bookingRepository;
        this.roomRepository = roomRepository;
        this.clock = clock;
    }

    @Override
    @Transactional
    public CalificacionResponse create(Long bookingId, CalificacionRequest request) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Reserva", bookingId));
        if (booking.getStatus() != BookingStatus.COMPLETED) {                       // EX-01
            throw new BusinessRuleException(BusinessRules.EX_01,
                    "Solo se puede calificar una reserva COMPLETED (estado actual: " + booking.getStatus() + ")");
        }
        if (reviewRepository.existsByBookingId(bookingId)) {                        // EX-02
            throw alreadyReviewed();
        }

        Review review = new Review();
        review.setBooking(booking);
        review.setScore(request.puntaje());
        review.setComment(request.comentario().trim());
        review.setCreatedAt(LocalDateTime.now(clock).truncatedTo(ChronoUnit.SECONDS));
        try {
            return DtoMapper.toResponse(reviewRepository.saveAndFlush(review));
        } catch (DataIntegrityViolationException ex) {
            // Dos solicitudes simultáneas: la restricción única de booking_id rechaza la segunda
            throw alreadyReviewed();
        }
    }

    @Override
    public List<CalificacionResponse> findByRoom(Long roomId) {
        requireRoom(roomId);
        return reviewRepository.findByBookingRoomIdOrderByCreatedAtDescIdDesc(roomId).stream()
                .map(DtoMapper::toResponse)
                .toList();
    }

    @Override
    public ResumenCalificacionesResponse summaryByRoom(Long roomId) {
        requireRoom(roomId);
        ReviewRepository.ScoreTotals totals = reviewRepository.sumScoresByRoomId(roomId);
        BigDecimal average = totals.getTotal() == 0
                ? BigDecimal.ZERO
                : BigDecimal.valueOf(totals.getScoreSum())
                        .divide(BigDecimal.valueOf(totals.getTotal()), 1, RoundingMode.HALF_UP);
        return new ResumenCalificacionesResponse(roomId, totals.getTotal(), average);
    }

    private void requireRoom(Long roomId) {
        if (!roomRepository.existsById(roomId)) {
            throw new ResourceNotFoundException("Sala", roomId);
        }
    }

    private static BusinessRuleException alreadyReviewed() {
        return new BusinessRuleException(BusinessRules.EX_02, "La reserva ya fue calificada");
    }
}
