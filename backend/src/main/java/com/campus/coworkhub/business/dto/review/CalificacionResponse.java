package com.campus.coworkhub.business.dto.review;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Calificación registrada. No incluye datos del miembro")
public record CalificacionResponse(
        @Schema(example = "1") Long id,
        @Schema(example = "7") Long reservaId,
        @Schema(example = "4") Integer puntaje,
        @Schema(example = "Buena sala, el proyector tarda en encender") String comentario,
        @Schema(example = "2030-06-03T13:00:00") LocalDateTime fecha
) {
}
