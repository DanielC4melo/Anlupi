package com.avaliacao.hitl.service;

import com.avaliacao.hitl.model.Assignment;
import com.avaliacao.hitl.model.Submission;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.langchain4j.model.googleai.GoogleAiGeminiChatModel;
import dev.langchain4j.model.chat.ChatLanguageModel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;

@Service
@Slf4j
public class GeminiService {

    private static final String PLACEHOLDER_KEY = "SUA_CHAVE_AQUI";

    private final String apiKey;
    private final String modelName;
    private final DemoEvaluationService demoEvaluationService;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private ChatLanguageModel chatModel;

    public GeminiService(
            @Value("${gemini.api.key}") String apiKey,
            @Value("${gemini.model}") String modelName,
            DemoEvaluationService demoEvaluationService) {
        this.apiKey = apiKey;
        this.modelName = modelName;
        this.demoEvaluationService = demoEvaluationService;
    }

    @PostConstruct
    void init() {
        if (!isApiKeyConfigured()) {
            log.warn("=======================================================");
            log.warn("GEMINI NÃO CONFIGURADO — usando avaliação local (demo)");
            log.warn("Configure gemini.api.key em application.properties");
            log.warn("ou defina a variável de ambiente GEMINI_API_KEY.");
            log.warn("Obtenha uma chave em: https://aistudio.google.com/app/apikey");
            log.warn("=======================================================");
            return;
        }

        this.chatModel = GoogleAiGeminiChatModel.builder()
                .apiKey(apiKey)
                .modelName(modelName)
                .temperature(0.2)
                .build();

        log.info("Gemini configurado com o modelo: {}", modelName);
    }

    public IAResult avaliar(Assignment assignment, Submission submission) {
        if (!isApiKeyConfigured()) {
            log.info("Usando avaliação local para submissão {}", submission.getId());
            return demoEvaluationService.avaliar(assignment, submission);
        }

        String prompt = buildPrompt(assignment, submission);

        try {
            log.info("Enviando submissão {} para avaliação pela IA", submission.getId());
            String resposta = chatModel.generate(prompt);
            log.info("Resposta da IA recebida: {}", resposta);
            IAResult resultado = parseResposta(resposta, assignment.getNotaMaxima());
            if (resultado.notaSugerida() == 0.0 && resultado.feedbackSugerido().contains("Não foi possível processar")) {
                log.warn("Falha ao interpretar resposta do Gemini — usando avaliação local");
                return demoEvaluationService.avaliar(assignment, submission);
            }
            return resultado;
        } catch (Exception e) {
            log.error("Erro ao chamar Gemini API: {} — usando avaliação local", e.getMessage());
            String aviso = mensagemFallback(e);
            return demoEvaluationService.avaliar(assignment, submission, aviso);
        }
    }

    private String mensagemFallback(Exception e) {
        String msg = e.getMessage() != null ? e.getMessage() : "";

        if (msg.contains("429") || msg.contains("RESOURCE_EXHAUSTED") || msg.contains("quota")) {
            return "Cota da API Gemini esgotada — avaliação local temporária. " +
                   "Aguarde alguns minutos ou verifique seu plano em https://aistudio.google.com";
        }
        if (msg.contains("API_KEY_INVALID") || msg.contains("API key not valid")) {
            return "Chave Gemini inválida — avaliação local temporária. Verifique a chave em application.properties";
        }
        if (msg.contains("403") || msg.contains("PERMISSION_DENIED")) {
            return "Sem permissão para usar este modelo Gemini — avaliação local temporária";
        }
        return "Falha na API Gemini — avaliação local temporária";
    }

    private boolean isApiKeyConfigured() {
        return apiKey != null
                && !apiKey.isBlank()
                && !PLACEHOLDER_KEY.equals(apiKey);
    }

    private String buildPrompt(Assignment assignment, Submission submission) {
        return """
                Você é um assistente de avaliação educacional. Avalie a resposta do aluno com base nos critérios fornecidos.
                
                ## Título da Atividade
                %s
                
                ## Enunciado
                %s
                
                ## Critérios de Correção
                %s
                
                ## Nota Máxima
                %.1f pontos
                
                ## Resposta do Aluno
                %s
                
                ## Instruções
                Retorne SOMENTE um JSON válido, sem texto adicional, markdown ou explicações, no seguinte formato:
                {"notaSugerida": <número entre 0 e %.1f>, "feedbackSugerido": "<feedback detalhado para o aluno>"}
                """.formatted(
                assignment.getTitulo(),
                assignment.getEnunciado(),
                assignment.getCriteriosCorrecao(),
                assignment.getNotaMaxima(),
                submission.getResposta(),
                assignment.getNotaMaxima()
        );
    }

    private IAResult parseResposta(String resposta, Double notaMaxima) {
        try {
            String json = resposta
                    .replaceAll("```json", "")
                    .replaceAll("```", "")
                    .trim();

            var node = objectMapper.readTree(json);
            double nota = node.get("notaSugerida").asDouble();
            String feedback = node.get("feedbackSugerido").asText();

            nota = Math.min(nota, notaMaxima);
            nota = Math.max(nota, 0.0);

            return new IAResult(nota, feedback);
        } catch (Exception e) {
            log.error("Erro ao parsear resposta da IA: {} | Resposta bruta: {}", e.getMessage(), resposta);
            return new IAResult(0.0, "Não foi possível processar o feedback automático. Avalie manualmente.");
        }
    }

    public record IAResult(Double notaSugerida, String feedbackSugerido) {}
}
