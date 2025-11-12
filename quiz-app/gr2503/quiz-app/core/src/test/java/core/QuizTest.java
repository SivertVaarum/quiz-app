package core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Tests for the Quiz class. */
class QuizTest {
  @Test
  @DisplayName("Tests Quiz constructor")
  void testQuizCreation() {
    List<Question> questions = DummyQuizData.getDummyQuestionList();
    Quiz quiz = new Quiz(questions, "Math Quiz");
    assertEquals("Math Quiz", quiz.getName());
    assertEquals(questions, quiz.getQuestions());
  }

  @Test
  @DisplayName("Tests invalid args to constructor")
  void testInvalidInit() {
    assertThrows(NullPointerException.class, () -> new Quiz(null, "hello"));
    assertThrows(
        NullPointerException.class,
        () -> new Quiz(Arrays.asList(DummyQuizData.getDummyQuestion(), null), "hello"));
    assertThrows(
        NullPointerException.class, () -> new Quiz(DummyQuizData.getDummyQuestionList(), null));
    assertThrows(
        IllegalArgumentException.class, () -> new Quiz(DummyQuizData.getDummyQuestionList(), ""));
  }

  @Test
  @DisplayName("Tests questionlist being immutable (not passing reference outside class)")
  void testImmutableQuestionsList() {
    List<Question> original = new ArrayList<>(List.of(DummyQuizData.getDummyQuestion()));
    Quiz quiz = new Quiz(original, "Quiz");
    original.add(DummyQuizData.getDummyQuestion());
    assertEquals(1, quiz.getQuestions().size());
  }
}
