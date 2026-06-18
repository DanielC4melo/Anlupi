package com.avaliacao.hitl.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "submissions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Submission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assignment_id", nullable = false)
    private Assignment assignment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "aluno_id", nullable = false)
    private User aluno;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String resposta;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;

    private Double notaSugerida;

    @Column(columnDefinition = "TEXT")
    private String feedbackSugerido;

    private Double notaFinal;

    @Column(columnDefinition = "TEXT")
    private String feedbackFinal;

    @Column(nullable = false)
    private LocalDateTime dataEntrega;

    public enum Status {
        SUBMITTED,
        PENDING_TEACHER_REVIEW,
        RELEASED
    }

    @PrePersist
    public void prePersist() {
        if (dataEntrega == null) {
            dataEntrega = LocalDateTime.now();
        }
        if (status == null) {
            status = Status.SUBMITTED;
        }
    }
}
