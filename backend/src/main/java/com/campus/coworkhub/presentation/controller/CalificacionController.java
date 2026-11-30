package com.campus.coworkhub.presentation.controller;

import com.campus.coworkhub.business.dto.review.CalificacionRequest;
import com.campus.coworkhub.business.dto.review.CalificacionResponse;
import com.campus.coworkhub.business.dto.review.ResumenCalificacionesResponse;
import com.campus.coworkhub.business.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "Calificaciones", description = "Calificación de reservas terminadas y opiniones por sala")
public class CalificacionController {

    private final ReviewService service;

    public CalificacionController(ReviewService service) {
        this.service = service;
    }

    @PostMapping("/reservas/{id}/calificacion")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('MEMBER') and @authz.ownsBooking(#id)")
    @Operation(summary = "Calificar una reserva (MEMBER, solo si es suya)",
            description = "EX-01: solo reservas COMPLETED. EX-02: cada reserva se califica una sola vez")
    public CalificacionResponse create(@PathVariable Long id, @Valid @RequestBody CalificacionRequest request) {
        return service.create(id, request);
    }

    @GetMapping("/salas/{id}/calificaciones")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Listar las calificaciones de una sala",
            description = "De la más reciente a la más antigua, sin datos del miembro")
    public List<CalificacionResponse> list(@PathVariable Long id) {
        return service.findByRoom(id);
    }

    @GetMapping("/salas/{id}/calificaciones/resumen")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Total y promedio de una sala",
            description = "Promedio con un decimal. Sin calificaciones, total y promedio son 0")
    public ResumenCalificacionesResponse summary(@PathVariable Long id) {
        return service.summaryByRoom(id);
    }
}
