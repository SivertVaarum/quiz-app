package rest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import core.DummyQuizData;
import core.Quiz;
import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.server.ResponseStatusException;
import persistence.QuizStorage;

@SpringBootTest
class QuizBackendControllerTests {

  private static QuizBackendService service;
  private static QuizBackendController controller;
  private static QuizStorage storage;
  private static List<String> keepQuizes;

  @BeforeAll
  static void setUp() {
    storage = new QuizBackendConfiguration().quizStorage();
    keepQuizes = storage.getQuizNameList();
    service = new QuizBackendService(storage);
    controller = new QuizBackendController(service);
  }

  @AfterAll
  static void deleteRemaining() throws IOException {
    List<String> toDelete =
        storage.getQuizNameList().stream().filter(q -> !keepQuizes.contains(q)).toList();

    for (String quiz : toDelete) {
      storage.delete(quiz);
    }
  }

  @Test
  @DisplayName("listQuizzesTest")
  void listQuizzesTest() {
    Quiz dummyQuiz = DummyQuizData.getDummyQuiz();
    controller.saveQuiz(dummyQuiz.getName(), dummyQuiz);

    assertTrue(controller.listQuizzes().stream().anyMatch(x -> x.equals(dummyQuiz.getName())));
    controller.deleteQuiz(dummyQuiz.getName());
    assertFalse(controller.listQuizzes().stream().anyMatch(x -> x.equals(dummyQuiz.getName())));
  }

  @Test
  @DisplayName("getQuizSaveQuizTest")
  void getQuizSaveQuizTest() {
    Quiz dummyQuiz = DummyQuizData.getDummyQuiz();
    controller.saveQuiz(dummyQuiz.getName(), dummyQuiz);
    assertEquals(dummyQuiz, controller.getQuiz(dummyQuiz.getName()));
    Quiz dunmQuiz2 = new Quiz(dummyQuiz.getQuestions(), " ");
    assertThrows(ResponseStatusException.class, () -> service.saveQuiz(dunmQuiz2));
  }

  @Test
  @DisplayName("deleteQuizTest")
  void deleteQuiz() {
    Quiz dummyQuiz = DummyQuizData.getDummyQuiz();
    controller.saveQuiz(dummyQuiz.getName(), dummyQuiz);
    assertThrows(ResponseStatusException.class, () -> controller.saveQuiz(" ", dummyQuiz));
    Quiz dummyQuiz2 = new Quiz(dummyQuiz.getQuestions(), " ");
    assertThrows(ResponseStatusException.class, () -> controller.saveQuiz(" ", dummyQuiz2));
    controller.deleteQuiz(dummyQuiz.getName());
    assertThrows(ResponseStatusException.class, () -> controller.getQuiz(dummyQuiz.getName()));
    assertThrows(ResponseStatusException.class, () -> controller.deleteQuiz(dummyQuiz.getName()));
  }
}
