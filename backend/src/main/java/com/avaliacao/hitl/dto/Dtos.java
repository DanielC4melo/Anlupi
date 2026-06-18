package com.avaliacao.hitl.dto;

import com.avaliacao.hitl.model.Assignment;
import com.avaliacao.hitl.model.Submission;
import com.avaliacao.hitl.model.User;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDateTime;

// ---- Requests ----

@Data
class CreateAssignmentRequest {
    @NotBlank public String titulo;
    @NotBlank public String enunciado;
    @NotBlank public String criteriosCorrecao;
    @NotNull  public Double notaMaxima;
}

@Data
class CreateSubmissionRequest {
    @NotNull  public Long assignmentId;
    @NotBlank public String resposta;
}

@Data
class ApproveSubmissionRequest {
    @NotNull  public Double notaFinal;
    @NotBlank public String feedbackFinal;
}

// ---- Responses ----

@Data
class UserResponse {
    public Long id;
    public String nome;
    public String email;
    public User.Role role;

    public static UserResponse from(User u) {
        UserResponse r = new UserResponse();
        r.id = u.getId(); r.nome = u.getNome();
        r.email = u.getEmail(); r.role = u.getRole();
        return r;
    }
}

@Data
class AssignmentResponse {
    public Long id;
    public String titulo;
    public String enunciado;
    public String criteriosCorrecao;
    public Double notaMaxima;
    public UserResponse professor;

    public static AssignmentResponse from(Assignment a) {
        AssignmentResponse r = new AssignmentResponse();
        r.id = a.getId(); r.titulo = a.getTitulo();
        r.enunciado = a.getEnunciado(); r.criteriosCorrecao = a.getCriteriosCorrecao();
        r.notaMaxima = a.getNotaMaxima(); r.professor = UserResponse.from(a.getProfessor());
        return r;
    }
}

@Data
class SubmissionResponse {
    public Long id;
    public AssignmentResponse assignment;
    public UserResponse aluno;
    public String resposta;
    public Submission.Status status;
    public Double notaSugerida;
    public String feedbackSugerido;
    public Double notaFinal;
    public String feedbackFinal;
    public LocalDateTime dataEntrega;

    public static SubmissionResponse from(Submission s) {
        SubmissionResponse r = new SubmissionResponse();
        r.id = s.getId();
        r.assignment = AssignmentResponse.from(s.getAssignment());
        r.aluno = UserResponse.from(s.getAluno());
        r.resposta = s.getResposta(); r.status = s.getStatus();
        r.notaSugerida = s.getNotaSugerida(); r.feedbackSugerido = s.getFeedbackSugerido();
        r.notaFinal = s.getNotaFinal(); r.feedbackFinal = s.getFeedbackFinal();
        r.dataEntrega = s.getDataEntrega();
        return r;
    }
}

@Data
class IAFeedbackResponse {
    public Double notaSugerida;
    public String feedbackSugerido;
}

// Exporta como classes públicas para uso no projeto
public class Dtos {
    public static class CreateAssignment extends CreateAssignmentRequest {}
    public static class CreateSubmission extends CreateSubmissionRequest {}
    public static class ApproveSubmission extends ApproveSubmissionRequest {}

    public static class UserRes extends UserResponse {
        public static UserRes from(User u) {
            UserRes r = new UserRes();
            r.id = u.getId();
            r.nome = u.getNome();
            r.email = u.getEmail();
            r.role = u.getRole();
            return r;
        }
    }

    public static class AssignmentRes extends AssignmentResponse {
        public static AssignmentRes from(Assignment a) {
            AssignmentRes r = new AssignmentRes();
            r.id = a.getId();
            r.titulo = a.getTitulo();
            r.enunciado = a.getEnunciado();
            r.criteriosCorrecao = a.getCriteriosCorrecao();
            r.notaMaxima = a.getNotaMaxima();
            r.professor = UserRes.from(a.getProfessor());
            return r;
        }
    }

    public static class SubmissionRes extends SubmissionResponse {
        public static SubmissionRes from(Submission s) {
            SubmissionRes r = new SubmissionRes();
            r.id = s.getId();
            r.assignment = AssignmentRes.from(s.getAssignment());
            r.aluno = UserRes.from(s.getAluno());
            r.resposta = s.getResposta();
            r.status = s.getStatus();
            r.notaSugerida = s.getNotaSugerida();
            r.feedbackSugerido = s.getFeedbackSugerido();
            r.notaFinal = s.getNotaFinal();
            r.feedbackFinal = s.getFeedbackFinal();
            r.dataEntrega = s.getDataEntrega();
            return r;
        }
    }

    public static class IAFeedback extends IAFeedbackResponse {}
}
