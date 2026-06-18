package com.avaliacao.hitl.repository;

import com.avaliacao.hitl.model.Submission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SubmissionRepository extends JpaRepository<Submission, Long> {
    List<Submission> findByStatus(Submission.Status status);
    List<Submission> findByAlunoIdAndStatus(Long alunoId, Submission.Status status);
    List<Submission> findByAlunoId(Long alunoId);
}
