package integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import client.logic.RemoteQuizAccess;
import core.DummyQuizData;
import core.Question;
import core.Quiz;
import java.io.IOException;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

class RemoteQuizAccessIntegration {

  static RemoteQuizAccess remote;
  static List<String> originalState;

  private <T extends Throwable> void batchAssertThrow(Class<T> exception, Executable... actions) {
    for (Executable action : actions) {
      assertThrows(exception, action);
    }
  }

  @BeforeAll
  static void setup() throws IOException {
    remote = new RemoteQuizAccess();
    originalState = remote.getQuizNamesRemote();
  }

  private static List<String> getNewQuizNames() throws IOException {
    List<String> currentState = remote.getQuizNamesRemote();
    return currentState.stream().filter(q -> !originalState.contains(q)).toList();
  }

  private void testOneQuiz(Quiz quiz) throws IOException {
    remote.saveRemoteQuiz(quiz);
    assertTrue(getNewQuizNames().contains(quiz.getName()));

    Quiz loadedQuiz = remote.getRemoteQuiz(quiz.getName());
    assertEquals(quiz.getName(), loadedQuiz.getName());
    assertEquals(quiz.getQuestions(), loadedQuiz.getQuestions());
  }

  private void testDelete(String name) throws IOException {
    assertTrue(getNewQuizNames().contains(name));
    remote.deleteRemoteQuiz(name);
    assertFalse(getNewQuizNames().contains(name));
  }

  @Test
  @DisplayName("Test normal flow for communication")
  void testNormalFlow() throws IOException {
    assertEquals(originalState, remote.getQuizNamesRemote());
    assertTrue(getNewQuizNames().isEmpty());

    List<Question> dummyQuestions = DummyQuizData.getDummyQuestionList();
    testOneQuiz(new Quiz(dummyQuestions, UUID.randomUUID().toString()));
    testOneQuiz(new Quiz(dummyQuestions, UUID.randomUUID().toString()));
    testOneQuiz(new Quiz(dummyQuestions, UUID.randomUUID().toString()));

    for (String quiz : getNewQuizNames()) {
      testDelete(quiz);
    }

    assertTrue(getNewQuizNames().isEmpty());
  }

  @Test
  @DisplayName("Test illegal arguments for methods")
  void testIllegalArgs() {
    batchAssertThrow(
        IllegalArgumentException.class,
        () -> remote.deleteRemoteQuiz(""),
        () -> remote.getRemoteQuiz(""));
  }

  @Test
  @DisplayName("Test non existing quiz")
  void testQuizNotExist() throws IOException {
    assertThrows(IOException.class, () -> remote.getRemoteQuiz(UUID.randomUUID().toString()));
    assertEquals(500, remote.deleteRemoteQuiz(UUID.randomUUID().toString()).get());
  }

  @Test
  @DisplayName("Test null args to methods")
  void testNullArgs() {
    batchAssertThrow(
        NullPointerException.class,
        () -> remote.deleteRemoteQuiz(null),
        () -> remote.saveRemoteQuiz(null),
        () -> remote.getRemoteQuiz(null));
  }

  @AfterAll
  static void cleanup() throws IOException {
    for (String quizName : getNewQuizNames()) {
      remote.deleteRemoteQuiz(quizName);
    }
  }
}
