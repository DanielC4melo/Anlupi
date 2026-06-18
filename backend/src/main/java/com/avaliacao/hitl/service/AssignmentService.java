package com.avaliacao.hitl.service;

import com.avaliacao.hitl.model.Assignment;
import com.avaliacao.hitl.model.User;
import com.avaliacao.hitl.repository.AssignmentRepository;
import com.avaliacao.hitl.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final UserRepository userRepository;

    public Assignment criar(String titulo, String enunciado, String criterios,
                            Double notaMaxima, Long professorId) {
        User professor = userRepository.findById(professorId)
                .orElseThrow(() -> new RuntimeException("Professor não encontrado: " + professorId));

        Assignment assignment = Assignment.builder()
                .titulo(titulo)
                .enunciado(enunciado)
                .criteriosCorrecao(criterios)
                .notaMaxima(notaMaxima)
                .professor(professor)
                .build();

        return assignmentRepository.save(assignment);
    }

    public List<Assignment> listarTodas() {
        return assignmentRepository.findAll();
    }

    public Assignment buscarPorId(Long id) {
        return assignmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Atividade não encontrada: " + id));
    }
}
