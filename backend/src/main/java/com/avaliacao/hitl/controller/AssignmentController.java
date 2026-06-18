package com.avaliacao.hitl.controller;

import com.avaliacao.hitl.dto.Dtos;
import com.avaliacao.hitl.model.Assignment;
import com.avaliacao.hitl.service.AssignmentService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/assignments")
@RequiredArgsConstructor
public class AssignmentController {

    private final AssignmentService assignmentService;

    @Data
    static class CreateRequest {
        @NotBlank public String titulo;
        @NotBlank public String enunciado;
        @NotBlank public String criteriosCorrecao;
        @NotNull  public Double notaMaxima;
        @NotNull  public Long professorId;
    }

    @PostMapping
    @PreAuthorize("hasRole('TEACHER')")
    public ResponseEntity<Dtos.AssignmentRes> criar(@Valid @RequestBody CreateRequest req) {
        Assignment a = assignmentService.criar(
                req.titulo, req.enunciado, req.criteriosCorrecao,
                req.notaMaxima, req.professorId);
        return ResponseEntity.ok(Dtos.AssignmentRes.from(a));
    }

    @GetMapping
    public ResponseEntity<List<Dtos.AssignmentRes>> listar() {
        return ResponseEntity.ok(
                assignmentService.listarTodas().stream()
                        .map(Dtos.AssignmentRes::from)
                        .toList()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<Dtos.AssignmentRes> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(Dtos.AssignmentRes.from(assignmentService.buscarPorId(id)));
    }
}
