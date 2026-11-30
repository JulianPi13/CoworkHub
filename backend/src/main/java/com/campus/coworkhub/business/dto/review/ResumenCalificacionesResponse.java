package com.campus.coworkhub.business.dto.review;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Total y promedio de las calificaciones de una sala (ambos 0 si no tiene)")
public record ResumenCalificacionesResponse(
        @Schema(example = "2") Long salaId,
        @Schema(example = "3") long total,
        @Schema(example = "4.3") BigDecimal promedio
) {
}
