package org.example.models;

import java.util.ArrayList;
import java.util.List;

public class ResultSummary {
    private int totalQuestions;
    private int answeredQuestions;
    private List<MateriaPuntaje> materias;
    private String recommendationUrl;

    private List<CursoRecomendado> cursosRecomendados = new ArrayList<>();


    public int getTotalQuestions() {
        return totalQuestions;
    }

    public void setTotalQuestions(int totalQuestions) {
        this.totalQuestions = totalQuestions;
    }

    public int getAnsweredQuestions() {
        return answeredQuestions;
    }

    public void setAnsweredQuestions(int answeredQuestions) {
        this.answeredQuestions = answeredQuestions;
    }

    public List<MateriaPuntaje> getMaterias() {
        return materias;
    }

    public void setMaterias(List<MateriaPuntaje> materias) {
        this.materias = materias;
    }

    public String getRecommendationUrl() {
        return recommendationUrl;
    }

    public void setRecommendationUrl(String recommendationUrl) {
        this.recommendationUrl = recommendationUrl;
    }

    public List<CursoRecomendado> getCursosRecomendados() {
        return cursosRecomendados;
    }

    public void setCursosRecomendados(List<CursoRecomendado> cursosRecomendados) {
        this.cursosRecomendados = cursosRecomendados;
    }

    @Override
    public String toString() {
        return "ResultSummary{" +
                "totalQuestions=" + totalQuestions +
                ", answeredQuestions=" + answeredQuestions +
                ", materias=" + materias +
                ", recommendationUrl='" + recommendationUrl + '\'' +
                ", cursosRecomendados=" + cursosRecomendados +
                '}';
    }

    public static class MateriaPuntaje {
        private String nombre;
        private int puntaje;

        public String getNombre() {
            return nombre;
        }

        public void setNombre(String nombre) {
            this.nombre = nombre;
        }

        public int getPuntaje() {
            return puntaje;
        }

        public void setPuntaje(int puntaje) {
            this.puntaje = puntaje;
        }

        @Override
        public String toString() {
            return "MateriaPuntaje{" +
                    "nombre='" + nombre + '\'' +
                    ", puntaje=" + puntaje +
                    '}';
        }
    }

    public static class CursoRecomendado {
        private String titulo;
        private String url;

        public CursoRecomendado(String titulo, String url) {
            this.titulo = titulo;
            this.url = url;
        }

        public String getTitulo() {
            return titulo;
        }

        public void setTitulo(String titulo) {
            this.titulo = titulo;
        }

        public String getUrl() {
            return url;
        }

        public void setUrl(String url) {
            this.url = url;
        }

        @Override
        public String toString() {
            return "CursoRecomendado{" +
                    "titulo='" + titulo + '\'' +
                    ", url='" + url + '\'' +
                    '}';
        }
    }
}
