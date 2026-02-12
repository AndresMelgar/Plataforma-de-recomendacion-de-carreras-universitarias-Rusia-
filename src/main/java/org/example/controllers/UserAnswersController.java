package org.example.controllers;

import org.example.models.UserAnswer;
import org.example.services.UserAnswerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user-answers")
public class UserAnswersController {

    @Autowired
    private UserAnswerService userAnswerService;

    @PostMapping
    public ResponseEntity<Void> submitAnswers(@RequestBody List<UserAnswer> answers) {
        userAnswerService.saveAnswers(answers);
        return ResponseEntity.ok().build();
    }
}
