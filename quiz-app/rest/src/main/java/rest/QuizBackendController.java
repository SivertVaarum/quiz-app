package rest;

import core.Quiz;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.util.List;
import java.util.Objects;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/** Controller for the REST server. The interface for the clients. */
@RestController
@RequestMapping(QuizBackendController.QUIZ_SERVICE_PATH)
public class QuizBackendController {

  public static final String QUIZ_SERVICE_PATH = "/quizzes";

  private final QuizBackendService quizService;

  /** Constructor for this class injecting the QuizBackendService helper class. */
  @SuppressFBWarnings(value = "EI_EXPOSE_REP2", justification = "Is injected by springboot")
  public QuizBackendController(QuizBackendService quizService) {
    this.quizService = quizService;
  }

  /** Sends a list of the names of all quizzes currently stored. */
  @GetMapping
  public List<String> listQuizzes() {
    return quizService.listQuizzes();
  }

  /** Get quiz by name. */
  // <Chat-gpt 5>
  @GetMapping("/{quizName}")
  public Quiz getQuiz(@PathVariable("quizName") String quizName) {
    return quizService.getQuiz(quizName);
  }

  /** Upsert quiz by name. Upsert means to either create or update if already existing. */
  @PutMapping("/{quizName}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void saveQuiz(@PathVariable("quizName") String quizName, @RequestBody Quiz quiz) {
    Objects.requireNonNull(quizName, "Quiz name cannot be null");
    Objects.requireNonNull(quiz, "Quiz body cannot be null");
    if (!quizName.equals(quiz.getName())) {
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST, "Path quizName must match quiz.getName()");
    }
    if (quizName.trim().isEmpty()) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quiz name cannot be empty");
    }
    quizService.saveQuiz(quiz);
  }

  /** Delete quiz by name. */
  @DeleteMapping("/{quizName}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void deleteQuiz(@PathVariable("quizName") String quizName) {
    Objects.requireNonNull(quizName, "Quiz name cannot be null");
    quizService.deleteQuiz(quizName);
  }
}
// </Chat-gpt 5>
