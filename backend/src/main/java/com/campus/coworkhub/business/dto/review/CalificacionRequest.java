package com.campus.coworkhub.business.dto.review;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Calificación de una reserva terminada")
public record CalificacionRequest(
        @Schema(example = "4", description = "Entero de 1 a 5") @NotNull @Min(1) @Max(5) Integer puntaje,
        @Schema(example = "Buena sala, el proyector tarda en encender") @NotBlank @Size(max = 500) String comentario
) {
}
