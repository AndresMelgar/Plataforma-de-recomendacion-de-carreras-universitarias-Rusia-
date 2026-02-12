package org.example.models;

import jakarta.persistence.*;

@Entity
@Table(name = "questions")
public class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "question_text")
    private String questionText;

    @Column(name = "option1")
    private String option1;

    @Column(name = "option2")
    private String option2;

    @Column(name = "option3")
    private String option3;

    @Column(name = "option4")
    private String option4;

    @Column(name = "correct_answer")
    private String correctAnswer;

    @Column(name = "question_type")
    private String type;

    @Column(name = "subject_id")
    private int subjectId;

    @Column(name = "question_image")
    private String questionImage;

    // Getters y setters

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getQuestionText() {
        return questionText;
    }

    public void setQuestionText(String questionText) {
        this.questionText = questionText;
    }

    public String getOption1() {
        return option1;
    }

    public void setOption1(String option1) {
        this.option1 = option1;
    }

    public String getOption2() {
        return option2;
    }

    public void setOption2(String option2) {
        this.option2 = option2;
    }

    public String getOption3() {
        return option3;
    }

    public void setOption3(String option3) {
        this.option3 = option3;
    }

    public String getOption4() {
        return option4;
    }

    public void setOption4(String option4) {
        this.option4 = option4;
    }

    public String getCorrectAnswer() {
        return correctAnswer;
    }

    public void setCorrect(String correctAnswer) {
        this.correctAnswer = correctAnswer;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public int getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(int subjectId) {
        this.subjectId = subjectId;
    }

    public String getQuestionImage() {
        return questionImage;
    }

    public void setQuestionImage(String questionImage) {
        this.questionImage = questionImage;
    }

    // Método que devuelve el nombre de la materia en función de subjectId
    public String getMateria() {
        switch (this.subjectId) {
            case 1: return "Mathematics";
            case 2: return "Computer Science";
            case 3: return "Russian Language";
            case 4: return "English Language";
            case 5: return "Physics";
            case 6: return "Chemistry";
            case 7: return "Biology";
            case 8: return "Geography";
            case 9: return "Social Studies";
            case 10: return "French Language";
            case 11: return "German Language";
            case 12: return "Spanish Language";
            case 13: return "Literature";
            case 14: return "History";
            default: return "Unknown Subject"; // Valor por defecto
        }
    }
}
