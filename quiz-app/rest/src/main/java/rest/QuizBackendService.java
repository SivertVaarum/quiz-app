package rest;

import core.Quiz;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.io.IOException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import persistence.QuizStorage;

/**
 * Service for managing quizzes in the backend, providing operations to list, retrieve, save, and
 * delete quizzes.
 */
@Service
public class QuizBackendService {
  private final QuizStorage quizStorage;

  /**
   * Constructs a new QuizBackendService with the provided quiz storage.
   *
   * @param quizStorage the storage implementation for quizzes, must not be null
   */
  @SuppressFBWarnings(value = "EI_EXPOSE_REP2", justification = "Is injected by springboot")
  public QuizBackendService(QuizStorage quizStorage) {
    Objects.requireNonNull(quizStorage);
    this.quizStorage = quizStorage;
  }

  /**
   * Retrieves a list of all available quiz names.
   *
   * @return a list of strings representing the names of all quizzes
   */
  public List<String> listQuizzes() {
    return quizStorage.getQuizNameList();
  }

  /**
   * Retrieves a specific quiz by its name.
   *
   * @param quizName the name of the quiz to retrieve, must not be null
   * @return the Quiz object if found
   * @throws ResponseStatusException if the quiz is not found (HTTP 404)
   */
  public Quiz getQuiz(String quizName) {
    Objects.requireNonNull(quizName);
    Optional<Quiz> quiz = quizStorage.getQuiz(quizName);
    if (quiz.isPresent()) {
      return quiz.get();
    }
    throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Quiz not found");
  }

  /**
   * Saves a quiz to the storage.
   *
   * @param quiz the Quiz object to save, must not be null
   * @throws ResponseStatusException if saving fails due to an IO error (HTTP 400)
   */
  public void saveQuiz(Quiz quiz) {
    Objects.requireNonNull(quiz);
    Objects.requireNonNull(quiz.getName());
    if (quiz.getName().trim().isEmpty()) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quiz name cannot be empty");
    }
    try {
      quizStorage.save(quiz);
    } catch (IOException e) {
      throw new ResponseStatusException(
          HttpStatus.INTERNAL_SERVER_ERROR, "Failed to save quiz: " + e.getMessage());
    }
  }

  /**
   * Deletes a quiz by its name.
   *
   * @param quizName the name of the quiz to delete, must not be null
   * @throws ResponseStatusException if deletion fails due to an IO error (HTTP 500)
   */
  public void deleteQuiz(String quizName) {
    Objects.requireNonNull(quizName);
    try {
      quizStorage.delete(quizName);
    } catch (IOException e) {
      throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not delete quiz");
    }
  }
}
