package kaguya.domain.question.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import kaguya.domain.question.model.entity.QuestionEntity;

public interface QuestionRepository extends JpaRepository<QuestionEntity, Long> {

    List<QuestionEntity> findByQuizIdxOrderBySortOrderAsc(Long quizIdx);

    @Query(value = """
            SELECT q.*
            FROM question q
            WHERE q.quiz_idx = :quizIdx
            ORDER BY random()
            LIMIT :count
            """, nativeQuery = true)
    List<QuestionEntity> findRandomQuestions(
            @Param("quizIdx") long quizIdx,
            @Param("count") int count
    );

    @Query(value = """
            SELECT q.*
            FROM question q
            WHERE q.quiz_idx = :quizIdx
              AND q.idx NOT IN (:excludedQuestionIdxs)
            ORDER BY random()
            LIMIT :count
            """, nativeQuery = true)
    List<QuestionEntity> findRandomQuestionsExcluding(
            @Param("quizIdx") long quizIdx,
            @Param("excludedQuestionIdxs") List<Long> excludedQuestionIdxs,
            @Param("count") int count
    );
}