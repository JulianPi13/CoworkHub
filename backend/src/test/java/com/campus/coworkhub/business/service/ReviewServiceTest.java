package com.campus.coworkhub.business.service;

import com.campus.coworkhub.business.dto.review.CalificacionRequest;
import com.campus.coworkhub.business.dto.review.CalificacionResponse;
import com.campus.coworkhub.business.exception.ResourceNotFoundException;
import com.campus.coworkhub.business.service.impl.ReviewServiceImpl;
import com.campus.coworkhub.persistence.entity.Booking;
import com.campus.coworkhub.persistence.entity.BookingStatus;
import com.campus.coworkhub.persistence.repository.BookingRepository;
import com.campus.coworkhub.persistence.repository.ReviewRepository;
import com.campus.coworkhub.persistence.repository.RoomRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** EX-01, EX-02 y promedio, con la hora fijada en 2030-06-03 13:00. */
class ReviewServiceTest {

    private static final ZoneId ZONE = ZoneId.of("America/Bogota");
    private static final LocalDateTime NOW = LocalDateTime.of(2030, 6, 3, 13, 0);
    private static final CalificacionRequest REQUEST = new CalificacionRequest(4, "  Buena sala  ");

    private final ReviewRepository reviews = mock(ReviewRepository.class);
    private final BookingRepository bookings = mock(BookingRepository.class);
    private final RoomRepository rooms = mock(RoomRepository.class);
    private final ReviewService service = new ReviewServiceImpl(reviews, bookings, rooms,
            Clock.fixed(NOW.atZone(ZONE).toInstant(), ZONE));
    private final Booking booking = new Booking();

    @BeforeEach
    void setUp() {
        booking.setId(7L);
        booking.setStatus(BookingStatus.COMPLETED);
        when(bookings.findById(7L)).thenReturn(Optional.of(booking));
        when(rooms.existsById(2L)).thenReturn(true);
        when(reviews.saveAndFlush(any())).thenAnswer(i -> i.getArgument(0));
    }

    @Test
    void calificaUnaReservaCompletada_conLaFechaDelClock() {
        CalificacionResponse response = service.create(7L, REQUEST);
        assertThat(response.reservaId()).isEqualTo(7L);
        assertThat(response.puntaje()).isEqualTo(4);
        assertThat(response.comentario()).isEqualTo("Buena sala");
        assertThat(response.fecha()).isEqualTo(NOW);
    }

    @Test
    void reservaNoCompletada_violaEX01() {
        for (BookingStatus status : BookingStatus.values()) {
            if (status == BookingStatus.COMPLETED) {
                continue;
            }
            booking.setStatus(status);
            assertThatThrownBy(() -> service.create(7L, REQUEST)).extracting("code").isEqualTo("EX-01");
        }
        verify(reviews, never()).saveAndFlush(any());
    }

    @Test
    void reservaYaCalificada_violaEX02() {
        when(reviews.existsByBookingId(7L)).thenReturn(true);
        assertThatThrownBy(() -> service.create(7L, REQUEST)).extracting("code").isEqualTo("EX-02");
    }

    @Test
    void siLaBaseRechazaElDuplicado_violaEX02() {
        when(reviews.saveAndFlush(any())).thenThrow(new DataIntegrityViolationException("uk_review_booking"));
        assertThatThrownBy(() -> service.create(7L, REQUEST)).extracting("code").isEqualTo("EX-02");
    }

    @Test
    void reservaOSalaInexistente_noEncontrada() {
        assertThatThrownBy(() -> service.create(99L, REQUEST)).isInstanceOf(ResourceNotFoundException.class);
        assertThatThrownBy(() -> service.findByRoom(99L)).isInstanceOf(ResourceNotFoundException.class);
        assertThatThrownBy(() -> service.summaryByRoom(99L)).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void promedioConUnDecimal_yCeroSinCalificaciones() {
        totals(3, 13);
        assertThat(service.summaryByRoom(2L).promedio()).isEqualByComparingTo("4.3");
        totals(4, 17); // 4.25 -> 4.3
        assertThat(service.summaryByRoom(2L).promedio()).isEqualByComparingTo("4.3");
        totals(0, 0);
        assertThat(service.summaryByRoom(2L).total()).isZero();
        assertThat(service.summaryByRoom(2L).promedio()).isEqualByComparingTo("0");
    }

    private void totals(long total, long sum) {
        when(reviews.sumScoresByRoomId(2L)).thenReturn(new ReviewRepository.ScoreTotals() {
            @Override
            public long getTotal() {
                return total;
            }

            @Override
            public long getScoreSum() {
                return sum;
            }
        });
    }
}
