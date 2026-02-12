package org.example.controllers;

import org.example.models.Question;
import org.example.services.QuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/questions")
public class QuestionController {
    @Autowired
    private QuestionService questionService;

    private final List<String> subjectNames = Arrays.asList(
            "Mathematics", "Computer Science", "Russian Language", "English Language",
            "Physics", "Chemistry", "Biology", "Geography", "Social Studies",
            "French Language", "German Language", "Spanish Language", "Literature", "History"
    );

    @GetMapping("/all")
    public ResponseEntity<List<Question>> getAllQuestions() {
        return ResponseEntity.ok(questionService.getAllQuestions());
    }

    // Obtener preguntas aleatorias por varias materias seleccionadas
    @GetMapping("/random")
    public ResponseEntity<List<Question>> getRandomQuestions(
            @RequestParam List<Long> subjectIds) {
        try {

            if (subjectIds.size() != 3) {
                return ResponseEntity.badRequest().body(null);
            }


            int questionsPerSubject = 10;


            List<Question> questions = questionService.getRandomQuestionsBySubjects(subjectIds, questionsPerSubject);
            return ResponseEntity.ok(questions);
        } catch (Exception e) {
            throw new RuntimeException("Error al obtener preguntas aleatorias: " + e.getMessage());
        }
    }

    @GetMapping("/subjects")
    public ResponseEntity<List<Map<String, Object>>> getAllSubjects() {
        List<Map<String, Object>> subjects = new ArrayList<>();
        for (int i = 0; i < subjectNames.size(); i++) {
            Map<String, Object> subject = new HashMap<>();
            subject.put("id", i + 1);
            subject.put("name", subjectNames.get(i));
            subjects.add(subject);
        }
        return ResponseEntity.ok(subjects);
    }

    @PostMapping("/create")
    public ResponseEntity<Question> createQuestion(@RequestBody Question question) {
        Question saved = questionService.saveQuestion(question);
        return ResponseEntity.ok(saved);
    }


    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<String> handleException(RuntimeException e) {
        return ResponseEntity.status(500).body(e.getMessage());
    }
}
