package kaguya.domain.quiz.grpc;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.function.Supplier;

import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import kaguya.domain.quiz.service.QuizInternalService;
import kaguya.domain.quiz.service.QuizInternalService.QuizQuestionRes;
import kaguya.grpc.quiz.GrpcGetAllQuizRequest;
import kaguya.grpc.quiz.GrpcGetPartQuizRequest;
import kaguya.grpc.quiz.GrpcGetQuizListResponse;
import kaguya.grpc.quiz.GrpcQuizData;
import kaguya.grpc.quiz.IsQuizRespons;
import kaguya.grpc.quiz.QuizIdxRequest;
import kaguya.grpc.quiz.QuizInternalServiceGrpc;
import lombok.RequiredArgsConstructor;
import net.devh.boot.grpc.server.service.GrpcService;

@GrpcService
@RequiredArgsConstructor
public class QuizInternalGrpcServer
        extends QuizInternalServiceGrpc.QuizInternalServiceImplBase {

    private final QuizInternalService quizInternalService;

    @Override
    public void isQuiz(
            QuizIdxRequest request,
            StreamObserver<IsQuizRespons> responseObserver
    ) {
        respond(responseObserver, () -> IsQuizRespons.newBuilder()
                .setIsQuiz(quizInternalService.isQuiz(request.getQuizIdx()))
                .build());
    }

    @Override
    public void getAllQuiz(
            GrpcGetAllQuizRequest request,
            StreamObserver<GrpcGetQuizListResponse> responseObserver
    ) {
        respond(responseObserver, () ->
                toQuizListProto(quizInternalService.getAllQuiz(request.getQuizIdx())));
    }

    @Override
    public void getPartQuiz(
            GrpcGetPartQuizRequest request,
            StreamObserver<GrpcGetQuizListResponse> responseObserver
    ) {
        respond(responseObserver, () -> toQuizListProto(quizInternalService.getPartQuiz(
                request.getQuizIdx(),
                request.getCount(),
                request.getExcludedQuestionIdxsList()
        )));
    }

    private GrpcGetQuizListResponse toQuizListProto(List<QuizQuestionRes> questions) {
        List<GrpcQuizData> quizzes = questions.stream()
                .map(this::toProto)
                .toList();

        return GrpcGetQuizListResponse.newBuilder()
                .addAllQuizzes(quizzes)
                .build();
    }

    private GrpcQuizData toProto(QuizQuestionRes question) {
        return GrpcQuizData.newBuilder()
                .setQuestionIdx(question.questionIdx())
                .setSortOrder(question.sortOrder())
                .setProblemText(textOrEmpty(question.problemText()))
                .setProblemUrl(textOrEmpty(question.problemUrl()))
                .setType(question.type())
                .addAllAnswer(question.answers())
                .build();
    }

    private String textOrEmpty(String value) {
        return value == null ? "" : value;
    }

    private <T> void respond(StreamObserver<T> observer, Supplier<T> operation) {
        T response;

        try {
            response = operation.get();
        } catch (IllegalArgumentException exception) {
            observer.onError(Status.INVALID_ARGUMENT
                    .withDescription(exception.getMessage())
                    .asRuntimeException());
            return;
        } catch (NoSuchElementException exception) {
            observer.onError(Status.NOT_FOUND
                    .withDescription(exception.getMessage())
                    .asRuntimeException());
            return;
        }

        observer.onNext(response);
        observer.onCompleted();
    }
}