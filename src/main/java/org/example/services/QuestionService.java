package org.example.services;

import org.example.models.Question;
import org.example.repositories.QuestionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
@Transactional
public class QuestionService {
    @Autowired
    private QuestionRepository questionRepository;

    public List<Question> getAllQuestions() {
        return questionRepository.findAll();
    }

    public List<Question> getRandomQuestionsBySubject(Long subjectId, int limit) {
        try {
            return questionRepository.findRandomBySubjectId(subjectId.intValue(), limit);
        } catch (Exception e) {
            throw new RuntimeException("Error al obtener preguntas para materia " + subjectId + ": " + e.getMessage());
        }
    }

    public Question saveQuestion(Question question) {
        return questionRepository.save(question);
    }


    public List<Question> getRandomQuestionsBySubjects(List<Long> subjectIds, int questionsPerSubject) {
        List<Question> questions = new ArrayList<>();
        for (Long subjectId : subjectIds) {
            List<Question> subjectQuestions = getRandomQuestionsBySubject(subjectId, questionsPerSubject);
            if (subjectQuestions != null) {
                questions.addAll(subjectQuestions);
            }
        }
        return questions;
    }
}