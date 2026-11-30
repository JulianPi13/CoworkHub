package com.campus.coworkhub.persistence.repository;

import com.campus.coworkhub.persistence.entity.Review;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    /** Total y suma de puntajes de una sala. */
    interface ScoreTotals {
        long getTotal();

        long getScoreSum();
    }

    boolean existsByBookingId(Long bookingId);

    /** Listado sin N+1: trae la reserva en la misma consulta. */
    @EntityGraph(attributePaths = "booking")
    List<Review> findByBookingRoomIdOrderByCreatedAtDescIdDesc(Long roomId);

    @Query("""
            select count(r) as total, coalesce(sum(r.score), 0) as scoreSum
            from Review r
            where r.booking.room.id = :roomId
            """)
    ScoreTotals sumScoresByRoomId(@Param("roomId") Long roomId);
}
