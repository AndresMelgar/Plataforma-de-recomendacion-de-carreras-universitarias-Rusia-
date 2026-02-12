package org.example.repositories;

import org.example.models.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface QuestionRepository extends JpaRepository<Question, Long> {
    @Query(value = "SELECT * FROM questions WHERE subject_id = :subjectId ORDER BY RANDOM() LIMIT :limit",
            nativeQuery = true)
    List<Question> findRandomBySubjectId(@Param("subjectId") int subjectId,
                                         @Param("limit") int limit);
}