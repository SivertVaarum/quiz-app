package client.logic;

import core.Question;
import core.Quiz;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.util.Iterator;
import java.util.Objects;
import java.util.UUID;

// <Grok 4>
/**
 * Singleton class that manages the state of the current quiz session. It handles loading a quiz,
 * tracking the score, navigating through questions, submitting answers, and determining if the quiz
 * is finished. This class provides a centralized context for the quiz application's state.
 */
// <\Grok 4>
public class QuizSession {
  // <Grok 4>
  /**
   * The singleton instance of QuizSession. Ensures only one instance exists throughout the
   * application.
   */
  // <\Grok 4>
  private static final QuizSession instance = new QuizSession();

  // <Grok 4>
  /**
   * The current question being presented to the user. Null if no quiz is loaded or quiz is
   * finished.
   */
  // <\Grok 4>
  private Question currentQuestion;

  // <Grok 4>
  /** The user's current score. Incremented for each correct answer. */
  // <\Grok 4>
  private int currentScore = 0;

  // <Grok 4>
  /** The total number of questions in the current quiz. */
  // <\Grok 4>
  private int totalQuestions = 0;

  // <Grok 4>
  /** Indicates whether the quiz has been completed. */
  // <\Grok 4>
  private boolean isFinished = false;

  /** Score increment for last answered question. */
  private int scoreIncrement;

  // <Grok 4>
  /** Indicates whether the last submitted answer was correct. */
  // <\Grok 4>
  private boolean isCorrect = false;

  /** Points received per question. */
  public static final int pointsPerQuestion = 100;

  private long startTimeMillis;
  private long endTimeMillis;

  private static final int START_TIME_SCORE_SECONDS = 5;
  private static final int END_TIME_SCORE_SECONDS = 100;
  private static final int FINAL_SCORE_AFTER_TIME = 1;

  // <Grok 4>
  /**
   * Iterator over the questions in the current quiz. Used for sequential navigation through
   * questions.
   */
  // <\Grok 4>
  private Iterator<Question> iterator;

  // <Grok 4>
  /**
   * Private constructor to prevent instantiation from outside the class. Enforces the singleton
   * pattern.
   */
  // <\Grok 4>
  private QuizSession() {}

  // <Grok 4>
  /**
   * Returns the singleton instance of QuizSession.
   *
   * @return the single instance of QuizSession
   */
  // <\Grok 4>
  @SuppressFBWarnings(
      value = "MS_EXPOSE_REP",
      justification =
          "This class is a mutable singleton; tests manually reset its state between tests.")
  public static QuizSession getInstance() {
    return instance;
  }

  // <Grok 4>
  /**
   * Returns the current score.
   *
   * @return the user's score
   */
  // <\Grok 4>
  public int getCurrentScore() {
    return currentScore;
  }

  /**
   * Returns the last score increment.
   *
   * @return last score increment
   */
  public int getScoreIncrement() {
    return scoreIncrement;
  }

  // <Grok 4>
  /**
   * Returns the total number of questions in the quiz.
   *
   * @return the total questions count
   */
  // <\Grok 4>
  public int getTotalQuestions() {
    return totalQuestions;
  }

  // <Grok 4>
  /**
   * Checks if the quiz is finished.
   *
   * @return true if all questions have been answered, false otherwise
   */
  // <\Grok 4>
  public boolean isFinished() {
    return isFinished;
  }

  // <Grok 4>
  /**
   * Checks if the last submitted answer was correct.
   *
   * @return true if the last answer was correct, false otherwise
   */
  // <\Grok 4>
  public boolean isCorrect() {
    return isCorrect;
  }

  // <Grok 4>
  /**
   * Returns the current question.
   *
   * @return the current Question, or null if no quiz is loaded or quiz is finished
   */
  // <\Grok 4>
  public Question getCurrentQuestion() {
    return currentQuestion;
  }

  // <Grok 4>
  /**
   * Advances to the next question in the quiz. Sets isFinished to true if no more questions are
   * available.
   *
   * @return the next Question, or null if the quiz is finished
   */
  // <\Grok 4>
  public Question nextQuestion() {
    if (!iterator.hasNext()) {
      isFinished = true;
      return null;
    }
    currentQuestion = iterator.next();
    startTimeMillis = System.currentTimeMillis();
    scoreIncrement = 0;
    return currentQuestion;
  }

  // <Grok 4>
  /**
   * Submits the user's answer for the current question. Updates the score if the answer is correct
   * and sets isCorrect accordingly.
   *
   * @param optionId the UUID of the selected option
   */
  // <\Grok 4>
  public void submitAnswer(UUID optionId) {
    Objects.requireNonNull(optionId);
    if (!currentQuestion.containsOptionId(optionId)) {
      throw new IllegalArgumentException("None of the options have the given option id");
    }

    if (optionId.equals(currentQuestion.getCorrectOptionId())) {
      endTimeMillis = System.currentTimeMillis();
      scoreIncrement = calculateScoreIncrement(startTimeMillis, endTimeMillis);
      currentScore += scoreIncrement;
      isCorrect = true;
    } else {
      isCorrect = false;
    }
  }

  // <Grok 4>
  /**
   * Set the current quiz for the session.
   *
   * @param quiz The quiz to use from now on
   */
  // <\Grok 4>
  public void setQuiz(Quiz quiz) {
    Objects.requireNonNull(quiz);
    reset();
    this.iterator = quiz.iterator();
    this.totalQuestions = quiz.getQuestions().size();
    nextQuestion();
  }

  // <Grok 4>
  /** Resets state of QuizSession. */
  // <\Grok 4>
  private void reset() {
    currentScore = 0;
    currentQuestion = null;
    totalQuestions = 0;
    isFinished = false;
    scoreIncrement = 0;
    isCorrect = false;
    startTimeMillis = 0;
    endTimeMillis = 0;
    iterator = null;
  }

  /**
   * Calculates what to increment the score by based on given start and end times.
   *
   * @param start the start time in milliseconds
   * @param end the end time in milliseconds
   * @return the final score for given question
   */
  protected int calculateScoreIncrement(long start, long end) {
    float durationSeconds = (end - start) / 1000f;
    if (durationSeconds <= START_TIME_SCORE_SECONDS) {
      return pointsPerQuestion;
    }
    if (durationSeconds > END_TIME_SCORE_SECONDS) {
      return 1;
    }
    return linearFunc(durationSeconds);
  }

  /**
   * Calculates the score based on a linear decrease relative to time used.
   *
   * @param x the elapsed time or time factor used in the scoring calculation
   * @return the computed score
   */
  private int linearFunc(float x) {

    return (int) Math.floor(-x + END_TIME_SCORE_SECONDS + FINAL_SCORE_AFTER_TIME);
  }
}
