package org.example.controllers;

import org.example.models.ResultSummary;
import org.example.services.CareerRecommendationService;
import org.example.services.UserAnswerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/results")
public class ResultsController {

    @Autowired
    private UserAnswerService userAnswerService;

    @Autowired
    private CareerRecommendationService recommendationService;

    // Endpoint para obtener resumen de resultados del usuario
    @GetMapping("/summary/{userId}")
    public ResponseEntity<ResultSummary> getResultsSummary(@PathVariable Long userId) {
        ResultSummary summary = userAnswerService.calculateResultsForUser(userId);
        return ResponseEntity.ok(summary);
    }

    // Endpoint para obtener recomendaciones de carrera
    @GetMapping("/recommend/{userId}")
    public ResponseEntity<String> getCareerRecommendation(@PathVariable Long userId) {
        ResultSummary summary = userAnswerService.calculateResultsForUser(userId);
        Map<String, Double> subjectScores = convertToSubjectScores(summary);


        List<String> recommendedCareers = recommendationService.recommendCareers(subjectScores);


        String response = String.join(", ", recommendedCareers);
        return ResponseEntity.ok(response);
    }

    // Conversión de ResultSummary a mapa de materia
    private Map<String, Double> convertToSubjectScores(ResultSummary summary) {
        Map<String, Double> scores = new HashMap<>();
        final int PREGUNTAS_POR_MATERIA = 10; // Confirmado desde tu lógica de evaluación

        if (summary.getMaterias() != null) {
            for (ResultSummary.MateriaPuntaje materia : summary.getMaterias()) {
                double percentage = (materia.getPuntaje() * 100.0) / PREGUNTAS_POR_MATERIA;
                scores.put(materia.getNombre(), percentage);
            }
        }


        scores.putIfAbsent("Russian Language", 0.0);
        return scores;
    }
}
