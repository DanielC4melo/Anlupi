package com.avaliacao.hitl.service;

import com.avaliacao.hitl.model.Assignment;
import com.avaliacao.hitl.model.Submission;
import org.springframework.stereotype.Service;

import java.util.Locale;

/**
 * Avaliação local usada quando a API Gemini não está disponível.
 * Analisa estrutura e extensão da resposta para gerar nota e feedback coerentes.
 */
@Service
public class DemoEvaluationService {

    public GeminiService.IAResult avaliar(Assignment assignment, Submission submission) {
        return avaliar(assignment, submission,
                "[Modo demonstração — configure a chave Gemini para avaliação com IA real]");
    }

    public GeminiService.IAResult avaliar(Assignment assignment, Submission submission, String aviso) {
        String resposta = submission.getResposta() != null ? submission.getResposta().trim() : "";
        double notaMaxima = assignment.getNotaMaxima();

        int palavras = contarPalavras(resposta);
        int paragrafos = contarParagrafos(resposta);
        boolean temIntroducao = contemAlgum(resposta, "é", "importância", "tema", "assunto", "reciclagem", "sociedade");
        boolean temArgumentos = contemAlgum(resposta, "além", "também", "benefício", "exemplo", "porque", "pois");
        boolean temConclusao = contemAlgum(resposta, "portanto", "assim", "conclusão", "dessa forma", "em suma", "logo");
        boolean temExemplo = contemAlgum(resposta, "exemplo", "experiência", "casa", "cidade", "prática");

        double nota = 0;
        StringBuilder feedback = new StringBuilder();
        feedback.append("[").append(aviso).append("]\n\n");

        // Estrutura (até 30% da nota)
        double notaEstrutura = 0;
        if (paragrafos >= 3) notaEstrutura += notaMaxima * 0.15;
        else if (paragrafos >= 2) notaEstrutura += notaMaxima * 0.10;
        if (temIntroducao) notaEstrutura += notaMaxima * 0.08;
        if (temConclusao) notaEstrutura += notaMaxima * 0.07;
        nota += notaEstrutura;

        // Argumentação (até 40% da nota)
        double notaArgumentacao = 0;
        if (temArgumentos) notaArgumentacao += notaMaxima * 0.20;
        if (temExemplo) notaArgumentacao += notaMaxima * 0.15;
        if (palavras >= 120) notaArgumentacao += notaMaxima * 0.05;
        nota += notaArgumentacao;

        // Clareza / extensão (até 30% da nota)
        double notaClareza = 0;
        if (palavras >= 80) notaClareza += notaMaxima * 0.15;
        else if (palavras >= 50) notaClareza += notaMaxima * 0.08;
        if (palavras >= 150) notaClareza += notaMaxima * 0.10;
        if (!resposta.isEmpty() && resposta.chars().filter(ch -> ch == '.').count() >= 3) {
            notaClareza += notaMaxima * 0.05;
        }
        nota += notaClareza;

        nota = Math.min(nota, notaMaxima);
        nota = Math.round(nota * 10.0) / 10.0;

        feedback.append("Pontos positivos:\n");
        if (palavras >= 100) feedback.append("• Boa extensão textual (").append(palavras).append(" palavras).\n");
        if (paragrafos >= 3) feedback.append("• Texto bem dividido em parágrafos.\n");
        if (temArgumentos) feedback.append("• Presença de argumentação e desenvolvimento das ideias.\n");
        if (temExemplo) feedback.append("• Uso de exemplos concretos para sustentar os argumentos.\n");
        if (temConclusao) feedback.append("• Conclusão identificada no texto.\n");

        feedback.append("\nPontos a melhorar:\n");
        if (palavras < 80) feedback.append("• Desenvolva mais a resposta — o texto está curto para o proposto.\n");
        if (!temConclusao) feedback.append("• Inclua uma conclusão mais explícita com proposta ou reflexão final.\n");
        if (!temExemplo) feedback.append("• Traga exemplos práticos para fortalecer a argumentação.\n");
        if (paragrafos < 3) feedback.append("• Organize melhor em introdução, desenvolvimento e conclusão.\n");

        feedback.append(String.format(Locale.forLanguageTag("pt-BR"),
                "\nNota sugerida: %.1f de %.1f. Revise os critérios da atividade antes de aprovar.",
                nota, notaMaxima));

        if (nota == 0 && resposta.isBlank()) {
            return new GeminiService.IAResult(0.0,
                    "[Modo demonstração] Resposta vazia — não foi possível avaliar o conteúdo.");
        }

        return new GeminiService.IAResult(nota, feedback.toString());
    }

    private int contarPalavras(String texto) {
        if (texto.isBlank()) return 0;
        return texto.trim().split("\\s+").length;
    }

    private int contarParagrafos(String texto) {
        if (texto.isBlank()) return 0;
        String[] partes = texto.split("\\n\\s*\\n");
        if (partes.length > 1) return partes.length;
        return texto.split("\\n").length;
    }

    private boolean contemAlgum(String texto, String... termos) {
        String lower = texto.toLowerCase(Locale.ROOT);
        for (String termo : termos) {
            if (lower.contains(termo.toLowerCase(Locale.ROOT))) return true;
        }
        return false;
    }
}
