package org.example.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class CareerRecommendationService {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    public List<String> recommendCareers(Map<String, Double> subjectScores) {
        String sql = """
            SELECT c.id, c.name, c.general_min_score, c.average_score_2023, c.average_score_2024,
                   csw.subject_name, csw.min_score
            FROM careers c
            JOIN career_subject_weights csw ON c.id = csw.career_id
            ORDER BY c.id
        """;

        Map<Integer, String> careerNames = new HashMap<>();
        Map<Integer, Integer> generalMinScores = new HashMap<>();
        Map<Integer, Double> avg2023 = new HashMap<>();
        Map<Integer, Double> avg2024 = new HashMap<>();
        Map<Integer, List<Materia>> careerSubjects = new HashMap<>();

        jdbcTemplate.query(sql, rs -> {
            int careerId = rs.getInt("id");
            String name = rs.getString("name");
            int generalMin = rs.getInt("general_min_score");
            double prom2023 = rs.getDouble("average_score_2023");
            double prom2024 = rs.getDouble("average_score_2024");
            String subject = rs.getString("subject_name");
            int min = rs.getInt("min_score");

            careerNames.put(careerId, name);
            generalMinScores.put(careerId, generalMin);
            avg2023.put(careerId, prom2023);
            avg2024.put(careerId, prom2024);
            careerSubjects.computeIfAbsent(careerId, k -> new ArrayList<>())
                    .add(new Materia(subject, min));
        });

        // Similitud de coseno usando promedio
        List<CarreraSimilitud> mejoresCarreras = new ArrayList<>();

        for (var entry : careerSubjects.entrySet()) {
            int careerId = entry.getKey();
            List<Materia> materias = entry.getValue();

            List<Double> estudiante = new ArrayList<>();
            boolean completo = true;
            for (Materia m : materias) {
                if (!subjectScores.containsKey(m.nombre)) {
                    completo = false;
                    break;
                }
                estudiante.add(subjectScores.get(m.nombre));
            }

            if (!completo) continue;

            double prom23 = avg2023.getOrDefault(careerId, 0.0);
            double prom24 = avg2024.getOrDefault(careerId, 0.0);
            if (prom23 == 0 || prom24 == 0) continue;

            double promedio = (prom23 + prom24) / 2.0;
            double[] ideal = new double[materias.size()];
            Arrays.fill(ideal, promedio / materias.size());

            double similarity = cosineSimilarity(estudiante, ideal);
            mejoresCarreras.add(new CarreraSimilitud(careerId, similarity));
        }

        // Ordenar por similitud
        mejoresCarreras.sort((a, b) -> Double.compare(b.similarity, a.similarity));
        List<Integer> top20Ids = mejoresCarreras.stream()
                .limit(30)
                .map(c -> c.id)
                .toList();

        // revision por minimos y afinidad
        List<Recomendacion> recomendaciones = new ArrayList<>();

        for (Integer careerId : top20Ids) {
            List<Materia> materias = careerSubjects.get(careerId);
            double total = 0;
            boolean cumpleMinimos = true;

            for (Materia m : materias) {
                if (!subjectScores.containsKey(m.nombre)) {
                    cumpleMinimos = false;
                    break;
                }
                double puntaje = subjectScores.get(m.nombre);
                if (puntaje < m.minimo) {
                    cumpleMinimos = false;
                    break;
                }
                total += puntaje;
            }

            if (!cumpleMinimos) continue;

            int minTotal = generalMinScores.getOrDefault(careerId, 0);
            if (total < minTotal) continue;

            double prom23 = avg2023.getOrDefault(careerId, 1.0);
            double prom24 = avg2024.getOrDefault(careerId, 1.0);
            double perc23 = (total / prom23) * 100;
            double perc24 = (total / prom24) * 100;

            if (perc23 < 80 || perc24 < 80) continue;

            String afinidad = (perc23 >= 95 && perc24 >= 95) ? "high affinity" : "medium affinity";
            double afinidadPromedio = (perc23 + perc24) / 2.0;

            recomendaciones.add(new Recomendacion(
                    careerNames.get(careerId), afinidad, total, afinidadPromedio
            ));
        }

        // devuelve las 6 mejores carreras
        recomendaciones.sort(Comparator.comparingDouble(r -> -r.total));
        List<String> resultado = new ArrayList<>();
        for (int i = 0; i < Math.min(6, recomendaciones.size()); i++) {
            Recomendacion r = recomendaciones.get(i);
            resultado.add(r.nombre + " (" + r.afinidad + " - " + String.format(Locale.US, "%.1f%%", r.porcentaje) + ")");
        }

        return resultado;
    }

    private double cosineSimilarity(List<Double> estudiante, double[] ideal) {
        double dot = 0, normA = 0, normB = 0;
        for (int i = 0; i < estudiante.size(); i++) {
            double a = estudiante.get(i);
            double b = ideal[i];
            dot += a * b;
            normA += a * a;
            normB += b * b;
        }
        return dot / (Math.sqrt(normA) * Math.sqrt(normB));
    }

    private static class Materia {
        String nombre;
        int minimo;

        Materia(String nombre, int minimo) {
            this.nombre = nombre;
            this.minimo = minimo;
        }
    }

    private static class Recomendacion {
        String nombre;
        String afinidad;
        double total;
        double porcentaje;

        Recomendacion(String nombre, String afinidad, double total, double porcentaje) {
            this.nombre = nombre;
            this.afinidad = afinidad;
            this.total = total;
            this.porcentaje = porcentaje;
        }
    }

    private static class CarreraSimilitud {
        int id;
        double similarity;

        CarreraSimilitud(int id, double similarity) {
            this.id = id;
            this.similarity = similarity;
        }
    }
}
