package org.example.services;

import org.example.User;
import org.example.models.*;
import org.example.repositories.UserAnswerRepository;
import org.example.repositories.QuestionRepository;
import org.example.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;


@Service
public class UserAnswerService {

    @Autowired
    private EmailService emailService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CareerRecommendationService careerRecommendationService;


    @Autowired
    private UserAnswerRepository userAnswerRepository;

    @Autowired
    private QuestionRepository questionRepository;

    public void saveAnswers(List<UserAnswer> answers) {
        userAnswerRepository.saveAll(answers);
    }

    public List<ResultDTO> checkAnswers(Long userId) {
        List<UserAnswer> userAnswers = userAnswerRepository.findAllByUserId(userId);
        List<ResultDTO> results = new ArrayList<>();

        for (UserAnswer answer : userAnswers) {
            ResultDTO result = new ResultDTO();
            result.setQuestionId(answer.getQuestionId());
            result.setUserAnswer(answer.getAnswer());

            String correctAnswer = questionRepository.findById(answer.getQuestionId())
                    .map(Question::getCorrectAnswer)
                    .orElse("Respuesta Desconocida");
            result.setCorrectAnswer(correctAnswer);

            result.setResult(answer.getAnswer().equals(correctAnswer) ? "Correcta" : "Incorrecta");
            results.add(result);
        }

        return results;
    }

    public ResultSummary calculateResultsForUser(Long userId) {
        List<ResultDTO> results = checkAnswers(userId);
        ResultSummary summary = new ResultSummary();

        // Mapa para almacenar puntajes por materia
        Map<Integer, ResultSummary.MateriaPuntaje> materiasMap = new HashMap<>();

        // Calcular puntajes por materia
        for (ResultDTO result : results) {
            Question question = questionRepository.findById(result.getQuestionId())
                    .orElseThrow(() -> new RuntimeException("Pregunta no encontrada"));

            // Obtener o crear la entrada para esta materia
            ResultSummary.MateriaPuntaje mp = materiasMap.computeIfAbsent(
                    question.getSubjectId(),
                    k -> {
                        ResultSummary.MateriaPuntaje newMp = new ResultSummary.MateriaPuntaje();
                        newMp.setNombre(question.getMateria()); // Usamos el método de la pregunta real
                        newMp.setPuntaje(0);
                        return newMp;
                    }
            );

            if ("Correcta".equals(result.getResult())) {
                mp.setPuntaje(mp.getPuntaje() + 1);
            }
        }

        summary.setTotalQuestions(30); // Total de preguntas
        summary.setAnsweredQuestions(results.size());
        summary.setMaterias(new ArrayList<>(materiasMap.values()));

        ResultSummary.MateriaPuntaje puntajeMasBajo = summary.getMaterias().stream()
                .min(Comparator.comparing(ResultSummary.MateriaPuntaje::getPuntaje))
                .orElse(null);

        Map<String, String> maps = new HashMap<>();
        maps.put("Mathematics", "math");
        maps.put("Computer Science", "inform");
        maps.put("Biology", "biology");
        maps.put("Physics", "physics");
        maps.put("Chemistry", "chem");
        maps.put("Geography", "geography");

        if (puntajeMasBajo != null) {
            String nombreMateria = puntajeMasBajo.getNombre();

            Map<String, List<String>> cursosPorMateria = new HashMap<>();
            cursosPorMateria.put("Computer Science", Arrays.asList(
                    "https://teach-in.ru/course/1?category=inform&term=T1&sort=title_asc",
                    "https://www.lektorium.tv/mooc?_ga=2.100445662.1388070481.1750765413-308641698.1750765413&_gl=1*180bo4z*_gcl_au*MTIyODY2MjM4Ny4xNzUwNzY1NDEz&_ga*MzA4NjQxNjk4LjE3NTA3NjU0MTM.*_ga_YSG27FE6BZ*czE3NTA3NjU0MTMkbzEkZzEkdDE3NTA3NjU0MTgkajU1JGwwJGgw&filters467051319=Аудитория__eq__Абитуриенты__and__Тема__eq__Робототехника+и+программирование__and__Доступ__eq__Бесплатный",
                    "https://openedu.ru/course/?group=2&status=can_enroll",
                    "https://www.coursera.org/search?query=Computer%20Science&topic=Computer%20Science&sortBy=BEST_MATCH",
                    "https://stepik.org/catalog/search?free=true&q=Computer%20Science"
            ));
            cursosPorMateria.put("Mathematics", Arrays.asList(
                    "https://teach-in.ru/course/1?category=math&term=T1&sort=title_asc",
                    "https://www.lektorium.tv/mooc?_ga=2.100445662.1388070481.1750765413-308641698.1750765413&_gl=1*180bo4z*_gcl_au*MTIyODY2MjM4Ny4xNzUwNzY1NDEz*_ga*MzA4NjQxNjk4LjE3NTA3NjU0MTM.*_ga_YSG27FE6BZ*_ga*MzA4NjQxNjk4LjE3NTA3NjU0MTM.*_ga_YSG27FE6BZ*czE3NTA3NjU0MTMkbzEkZzEkdDE3NTA3NjU0MTgkajU1JGwwJGgw&filters467051319=Аудитория__eq__Абитуриенты__and__Тема__eq__Математика__and__Доступ__eq__Бесплатный",
                    "https://openedu.ru/course/?group=123&status=can_enroll",
                    "https://stepik.org/catalog/search?free=true&q=егэ%20математика",
                    "https://www.coursera.org/search?query=математика&sortBy=BEST_MATCH"
            ));
            cursosPorMateria.put("Biology", Arrays.asList(
                    "https://teach-in.ru/course/1?category=biology&term=T1&sort=title_asc",
                    "https://openedu.ru/course/?group=173&status=can_enroll",
                    "https://stepik.org/catalog/search?free=true&q=биология%20егэ",
                    "https://www.lektorium.tv/mooc?filters467051319=Тема__eq__Биология+и+экология+__and__Доступ__eq__Бесплатный"
            ));
            cursosPorMateria.put("Physics", Arrays.asList(
                    "https://teach-in.ru/course/1?category=physics&term=T1&sort=title_asc",
                    "https://stepik.org/catalog/search?free=true&q=физика%20егэ",
                    "https://openedu.ru/course/?group=183&status=can_enroll"
            ));
            cursosPorMateria.put("Social Studies", Arrays.asList(
                    "https://stepik.org/catalog/search?free=true&q= обществознание",
                    "https://openedu.ru/course/?group=82&status=can_enroll",
                    "https://www.coursera.org/search?query=Социальные%20исследования&topic=Social%20Sciences&sortBy=BEST_MATCH"
            ));
            cursosPorMateria.put("Chemistry", Arrays.asList(
                    "https://teach-in.ru/course/1?category=chem&term=T1&sort=title_asc",
                    "https://openedu.ru/course/?group=154&status=can_enroll",
                    "https://stepik.org/catalog/search?free=true&q=егэ%20химия",
                    "https://www.coursera.org/search?query=chemistry&sortBy=BEST_MATCH"
            ));
            cursosPorMateria.put("Geography", Arrays.asList(
                    "https://teach-in.ru/course/1?category=geography&term=T1&sort=title_asc",
                    "https://openedu.ru/course/?group=184&status=can_enroll",
                    "https://stepik.org/catalog/search?free=true&q=егэ%20География",
                    "https://www.coursera.org/search?query=geography&sortBy=BEST_MATCH"
            ));
            cursosPorMateria.put("History", Arrays.asList(
                    "https://openedu.ru/course/?group=549&status=can_enroll",
                    "https://stepik.org/catalog/search?free=true&q=история%20егэ",
                    "https://www.lektorium.tv/mooc?filters467051319=Тема__eq__История+и+культура__and__Доступ__eq__Бесплатный"
            ));
            cursosPorMateria.put("Literature", Arrays.asList(
                    "https://openedu.ru/course/?group=529&status=can_enroll",
                    "https://openedu.ru/course/?group=16&status=can_enroll",
                    "https://stepik.org/catalog/search?free=true&q=егэ%20литература"
            ));
            cursosPorMateria.put("Russian Language", Arrays.asList(
                    "https://openedu.ru/course/?group=19&status=can_enroll",
                    "https://stepik.org/catalog/search?free=true&q=ЕГЭ%20РУССКИЙ%20ЯЗЫК",
                    "https://www.lektorium.tv/mooc?filters467051319=Тема__eq__Языки__and__Доступ__eq__Бесплатный"
            ));
            cursosPorMateria.put("French Language", Arrays.asList(
                    "https://stepik.org/catalog/search?free=true&q=французский%20язык",
                    "https://www.lektorium.tv/mooc?filters467051319=Поиск__find__французски",
                    "https://www.coursera.org/search?query=french%20language&sortBy=BEST_MATCH"
            ));
            cursosPorMateria.put("German Language", Arrays.asList(
                    "https://stepik.org/catalog/search?free=true&q=немецкий%20язык",
                    "https://www.deutschakademie.de/online-deutschkurs/russisch/deutschkurs/nach-level",
                    "https://stepik.org/catalog/search?free=true&q=Немецкий%20язык%20ЕГЭ%20"
            ));
            cursosPorMateria.put("English Language", Arrays.asList(
                    "https://stepik.org/catalog/search?free=true&q=английский%20язык",
                    "https://openedu.ru/course/?group=19&status=can_enroll&q=Английский%20язык",
                    "https://www.coursera.org/search?query=english%20language&sortBy=BEST_MATCH"
            ));
            cursosPorMateria.put("Spanish Language", Arrays.asList(
                    "https://stepik.org/catalog/search?free=true&q=испанский%20язык",
                    "https://openedu.ru/course/?group=19&status=can_enroll",
                    "https://www.coursera.org/search?query=Spanish%20Language&sortBy=BEST_MATCH"
            ));

            List<String> urls = cursosPorMateria.get(nombreMateria);
            if (urls != null) {
                // Usamos un separador personalizado que luego el frontend dividirá
                String urlFinal = String.join("|||", urls);
                summary.setRecommendationUrl(urlFinal);
            }
        }
        // Obtener datos del usuario
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // Armar resumen de materias y mapa de puntajes para recomendación
        StringBuilder resumenMaterias = new StringBuilder();
        Map<String, Double> subjectScores = new HashMap<>();

        for (ResultSummary.MateriaPuntaje mp : summary.getMaterias()) {
            resumenMaterias.append(mp.getNombre())
                    .append(": ")
                    .append(mp.getPuntaje())
                    .append("/10\n");

            subjectScores.put(mp.getNombre(), (double) mp.getPuntaje() * 10); // escala de 0 a 100
        }

        // Obtener nombre de la materia más baja
        String materiaBaja = puntajeMasBajo != null ? puntajeMasBajo.getNombre() : "Ninguna";

        // Obtener cursos sugeridos
        String cursosSugeridos = summary.getRecommendationUrl() != null
                ? summary.getRecommendationUrl().replace("|||", "\n- ")
                : "No se encontraron cursos.";

        // Obtener carreras recomendadas reales
        List<String> carreras = careerRecommendationService.recommendCareers(subjectScores);
        String carrerasRecomendadas = String.join("\n", carreras);

        // Armar mensaje final
        String body = String.format("""
Hello %s,

Thank you for completing the university orientation test.

Here are your results:
%s
Your weakest subject was: %s

Recommended courses to improve:
- %s

Recommended study programs:
%s

        We wish you great success in your academic journey!
        """, user.getName(), resumenMaterias, materiaBaja, cursosSugeridos, carrerasRecomendadas);

        // Enviar el correo
        emailService.sendResultsEmail(user.getEmail(), "Tus resultados del test", body);

        return summary;
    }
}
