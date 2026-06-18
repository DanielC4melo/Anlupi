package com.avaliacao.hitl.controller;

import com.avaliacao.hitl.dto.Dtos;
import com.avaliacao.hitl.model.Submission;
import com.avaliacao.hitl.service.SubmissionService;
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
@RequestMapping("/api/submissions")
@RequiredArgsConstructor
public class SubmissionController {

    private final SubmissionService submissionService;

    @Data
    static class SubmitRequest {
        @NotNull  public Long assignmentId;
        @NotNull  public Long alunoId;
        @NotBlank public String resposta;
    }

    @Data
    static class ApproveRequest {
        @NotNull  public Double notaFinal;
        @NotBlank public String feedbackFinal;
    }

    /** Aluno envia resposta → IA avalia automaticamente */
    @PostMapping
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<Dtos.SubmissionRes> submeter(@Valid @RequestBody SubmitRequest req) {
        Submission s = submissionService.criar(req.assignmentId, req.alunoId, req.resposta);
        return ResponseEntity.ok(Dtos.SubmissionRes.from(s));
    }

    /** Professor lista submissões aguardando revisão */
    @GetMapping("/pending")
    @PreAuthorize("hasRole('TEACHER')")
    public ResponseEntity<List<Dtos.SubmissionRes>> pendentes() {
        return ResponseEntity.ok(
                submissionService.listarPendentes().stream()
                        .map(Dtos.SubmissionRes::from)
                        .toList()
        );
    }

    /** Professor aprova com nota e feedback finais */
    @PutMapping("/{id}/approve")
    @PreAuthorize("hasRole('TEACHER')")
    public ResponseEntity<Dtos.SubmissionRes> aprovar(
            @PathVariable Long id,
            @Valid @RequestBody ApproveRequest req) {
        Submission s = submissionService.aprovar(id, req.notaFinal, req.feedbackFinal);
        return ResponseEntity.ok(Dtos.SubmissionRes.from(s));
    }

    /** Aluno visualiza suas notas liberadas */
    @GetMapping("/released")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<List<Dtos.SubmissionRes>> liberadas(@RequestParam Long alunoId) {
        return ResponseEntity.ok(
                submissionService.listarLiberadas(alunoId).stream()
                        .map(Dtos.SubmissionRes::from)
                        .toList()
        );
    }
}
