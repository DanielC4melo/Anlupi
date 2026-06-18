package com.avaliacao.hitl.service;

import com.avaliacao.hitl.model.*;
import com.avaliacao.hitl.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class SubmissionService {

    private final SubmissionRepository submissionRepository;
    private final AssignmentRepository assignmentRepository;
    private final UserRepository userRepository;
    private final GeminiService geminiService;

    @Transactional
    public Submission criar(Long assignmentId, Long alunoId, String resposta) {
        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new RuntimeException("Atividade não encontrada: " + assignmentId));

        User aluno = userRepository.findById(alunoId)
                .orElseThrow(() -> new RuntimeException("Aluno não encontrado: " + alunoId));

        Submission submission = Submission.builder()
                .assignment(assignment)
                .aluno(aluno)
                .resposta(resposta)
                .status(Submission.Status.SUBMITTED)
                .build();

        submission = submissionRepository.save(submission);
        log.info("Submissão {} criada com status SUBMITTED", submission.getId());

        // Invoca IA de forma síncrona (simplificado para o projeto)
        GeminiService.IAResult resultado = geminiService.avaliar(assignment, submission);

        submission.setNotaSugerida(resultado.notaSugerida());
        submission.setFeedbackSugerido(resultado.feedbackSugerido());
        submission.setStatus(Submission.Status.PENDING_TEACHER_REVIEW);
        submission = submissionRepository.save(submission);
        log.info("Submissão {} atualizada para PENDING_TEACHER_REVIEW", submission.getId());

        return submission;
    }

    public List<Submission> listarPendentes() {
        return submissionRepository.findByStatus(Submission.Status.PENDING_TEACHER_REVIEW);
    }

    public List<Submission> listarLiberadas(Long alunoId) {
        return submissionRepository.findByAlunoIdAndStatus(alunoId, Submission.Status.RELEASED);
    }

    @Transactional
    public Submission aprovar(Long submissionId, Double notaFinal, String feedbackFinal) {
        Submission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new RuntimeException("Submissão não encontrada: " + submissionId));

        submission.setNotaFinal(notaFinal);
        submission.setFeedbackFinal(feedbackFinal);
        submission.setStatus(Submission.Status.RELEASED);

        submission = submissionRepository.save(submission);
        log.info("Submissão {} aprovada pelo professor com nota {}", submissionId, notaFinal);
        return submission;
    }
}
