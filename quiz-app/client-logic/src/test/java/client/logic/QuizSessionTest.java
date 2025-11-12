package client.logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import core.DummyQuizData;
import core.Question;
import core.Quiz;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

/** Test for the QuizSession class. */
class QuizSessionTest {
  private QuizSession session;
  private Quiz quiz;
  private Random rand = new Random();

  private <T extends Throwable> void batchAssertThrow(Class<T> exception, Executable... actions) {
    for (Executable action : actions) {
      assertThrows(exception, action);
    }
  }

  @BeforeEach
  void setUp() {
    session = QuizSession.getInstance();

    quiz = DummyQuizData.getDummyQuiz();
    session.setQuiz(quiz);
  }

  @Test
  @DisplayName("Test throw if passing null value")
  void testThrowIfNull() {
    batchAssertThrow(
        NullPointerException.class, () -> session.setQuiz(null), () -> session.submitAnswer(null));
  }

  @Test
  @DisplayName("Test throw if passing illegal args")
  void testIllegalArgs() {
    batchAssertThrow(
        IllegalArgumentException.class,
        () ->
            session.submitAnswer(
                // random uuid will not be contained in one of the options
                UUID.randomUUID()));
  }

  private void testCurrentQuiz(List<Question> questionList) {
    assertEquals(session.getCurrentScore(), 0);
    int length = session.getTotalQuestions();

    for (int i = 0; i < length; i++) {
      Question currentQuestion = questionList.get(i);
      assertEquals(session.isFinished(), false);
      assertEquals(currentQuestion, session.getCurrentQuestion());

      boolean chooseCorrect = rand.nextFloat() < 0.5;
      UUID optionId = currentQuestion.getCorrectOptionId();
      if (!chooseCorrect) {
        UUID newOptionId = currentQuestion.getOptions()[0].getId();
        if (newOptionId.equals(optionId)) {
          optionId = currentQuestion.getOptions()[1].getId();
        } else {
          optionId = newOptionId;
        }
      }
      int scoreBefore = session.getCurrentScore();
      session.submitAnswer(optionId);
      assertEquals(chooseCorrect, session.isCorrect());
      if (chooseCorrect) {
        assertTrue(session.getCurrentScore() == scoreBefore + QuizSession.pointsPerQuestion);
      } else {
        assertTrue(session.getCurrentScore() == scoreBefore);
      }
      session.nextQuestion();
    }
    assertEquals(session.isFinished(), true);
  }

  @Test
  @DisplayName("Test normal flow")
  void testFlow() {
    // Test initial state
    assertEquals(session.getTotalQuestions(), quiz.getQuestions().size());
    testCurrentQuiz(quiz.getQuestions());

    List<Question> newQuestions = DummyQuizData.getDummyQuestionList(10);
    session.setQuiz(new Quiz(newQuestions, "New dummy quiz"));
    assertEquals(session.getCurrentQuestion(), newQuestions.get(0));
    testCurrentQuiz(newQuestions);
  }

  @Test
  @DisplayName("TestCalculateScoreIncrement")
  void testCalculateScoreIncrement() {

    var result = session.calculateScoreIncrement(0L, 1000L);
    assertEquals(100, result);

    result = session.calculateScoreIncrement(0L, 5000L);
    assertEquals(100, result);

    result = session.calculateScoreIncrement(0L, 20000L);
    assertEquals(81, result);

    result = session.calculateScoreIncrement(5000L, 60000L);
    assertEquals(46, result);

    result = session.calculateScoreIncrement(0L, 100001L);
    assertEquals(1, result);
  }
}
