package kaguya.domain.quiz.service;

import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import kaguya.domain.question.model.entity.QuestionEntity;
import kaguya.domain.question.repository.QuestionRepository;
import kaguya.domain.quiz.repository.QuizRepository;
import lombok.RequiredArgsConstructor;

import java.util.Map;
import java.util.stream.Collectors;

import kaguya.domain.answer.model.entity.AnswerEntity;
import kaguya.domain.answer.repository.AnswerRepository;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class QuizInternalService {

    private static final int MAX_QUESTION_COUNT = 10;

    private final QuizRepository quizRepository;
    private final QuestionRepository questionRepository;
    private final AnswerRepository answerRepository;

    public boolean isQuiz(long quizIdx) {
        if (quizIdx <= 0) {
            throw new IllegalArgumentException("quiz_idx는 양수여야 합니다.");
        }

        return quizRepository.existsById(quizIdx);
    }

    public List<QuizQuestionRes> getAllQuiz(long quizIdx) {
        requireQuiz(quizIdx);

        List<QuestionEntity> questions =
                questionRepository.findByQuizIdxOrderBySortOrderAsc(quizIdx);

        return toResponses(questions);
    }

    public List<QuizQuestionRes> getPartQuiz(
            long quizIdx,
            int count,
            List<Long> excludedQuestionIdxs
    ) {
        if (count < 1 || count > MAX_QUESTION_COUNT) {
            throw new IllegalArgumentException("count는 1 이상 10 이하여야 합니다.");
        }

        if (excludedQuestionIdxs.stream().anyMatch(idx -> idx <= 0)) {
            throw new IllegalArgumentException("제외할 문항 ID는 양수여야 합니다.");
        }

        requireQuiz(quizIdx);

        List<QuestionEntity> questions = excludedQuestionIdxs.isEmpty()
                ? questionRepository.findRandomQuestions(quizIdx, count)
                : questionRepository.findRandomQuestionsExcluding(
                        quizIdx, excludedQuestionIdxs, count
                );

        return toResponses(questions);
    }

    private void requireQuiz(long quizIdx) {
        if (!isQuiz(quizIdx)) {
            throw new NoSuchElementException("퀴즈가 존재하지 않습니다.");
        }
    }

    private List<QuizQuestionRes> toResponses(List<QuestionEntity> questions) {
    if (questions.isEmpty()) {
        return List.of();
    }

    List<Long> questionIdxs = questions.stream()
            .map(QuestionEntity::getIdx)
            .toList();

    Map<Long, List<String>> answersByQuestionIdx = answerRepository
            .findByQuestionIdxIn(questionIdxs)
            .stream()
            .collect(Collectors.groupingBy(
                    AnswerEntity::getQuestionIdx,
                    Collectors.mapping(AnswerEntity::getAnswer, Collectors.toList())
            ));

    return questions.stream()
            .map(question -> new QuizQuestionRes(
                    question.getIdx(),
                    question.getSortOrder(),
                    question.getProblemText(),
                    question.getProblemUrl(),
                    question.getType(),
                    answersByQuestionIdx.getOrDefault(question.getIdx(), List.of())
            ))
            .toList();
}

public record QuizQuestionRes(
        long questionIdx,
        int sortOrder,
        String problemText,
        String problemUrl,
        String type,
        List<String> answers
) {}
}