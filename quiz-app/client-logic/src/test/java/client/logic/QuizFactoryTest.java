package client.logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import core.Question;
import core.Quiz;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

/** Tests the QuizFactory class, every @DisplayNames is written by Chatgpt-5. */
class QuizFactoryTest {

  private QuizFactory factory;
  private String q1String = "What letter is first in alphabet?";
  private String q2String = "What letter is second in alphabet?";
  private String q3String = "What letter is third in alphabet?";
  private String[] alphabet = new String[] {"A", "B", "C", "D"};
  private String[] shortAlphabet = new String[] {"A", "B"};

  private <T extends Throwable> void batchAssertThrow(Class<T> exception, Executable... actions) {
    for (Executable action : actions) {
      assertThrows(exception, action);
    }
  }

  @BeforeEach
  void setUp() {
    factory = new QuizFactory();
    factory.addQuestion(q1String, alphabet, 0);
    factory.addQuestion(q2String, alphabet, 1);
    factory.addQuestion(q3String, alphabet, 2);
  }

  @Test
  @DisplayName("returns question at current editing index")
  void testGetCurrentQuestion() {
    factory.setEditingIndex(1);
    Question current = factory.getCurrentQuestion().orElseThrow();
    assertEquals(q2String, current.getQuestionText());
  }

  @Test
  @DisplayName("adds questions to the created quiz")
  void testAddQuestion() {
    Quiz quiz = factory.createQuiz("Alphabet").orElseThrow();
    List<Question> questions = quiz.getQuestions();
    assertEquals(3, questions.size());

    Question current = questions.get(1);
    assertEquals(q2String, current.getQuestionText());
    assertEquals("B", current.getCorrectOption().getText());
  }

  @Test
  @DisplayName("adds no questions to factory")
  void testEmptyQuestionList() {
    QuizFactory empty = new QuizFactory();
    assertThrows(IllegalStateException.class, () -> empty.createQuiz("My quiz"));
  }

  @Test
  @DisplayName("tests illegal arguments to methods")
  void testIllegalArguments() {
    batchAssertThrow(
        IllegalArgumentException.class,
        () -> factory.createQuiz(""),
        () -> factory.addQuestion("", alphabet, 2),
        () -> factory.addQuestion(q1String, shortAlphabet, 2),
        () -> factory.addQuestion(q2String, new String[] {"A"}, 0),
        () -> factory.addQuestion(q2String, new String[] {"A", ""}, 0),
        () -> factory.addQuestion(q2String, alphabet, -1),
        () -> factory.setEditingIndex(-1),
        () -> factory.setEditingIndex(3));
  }

  @Test
  @DisplayName("throws if passed null values")
  void testThrowIfNull() {
    batchAssertThrow(
        NullPointerException.class,
        () -> factory.addQuestion(null, alphabet, 3),
        () -> factory.addQuestion(q1String, null, 3),
        () -> factory.forEachQuestion(null),
        () -> factory.createQuiz(null));
  }

  @Test
  @DisplayName("iterates through all questions then stops")
  void testIterator() {
    Optional<Quiz> quiz = factory.createQuiz("test");
    Iterator<Question> iterator = quiz.get().iterator();
    assertNotNull(iterator.next());
    assertNotNull(iterator.next());
    assertNotNull(iterator.next());
    assertFalse(iterator.hasNext());
  }

  @Test
  @DisplayName("applies action to every stored question")
  void testForEachQuestion() {
    var visited = new ArrayList<Question>();
    factory.forEachQuestion(visited::add);

    assertEquals(3, visited.size());
    assertEquals(q1String, visited.get(0).getQuestionText());
    assertEquals(q2String, visited.get(1).getQuestionText());
    assertEquals(q3String, visited.get(2).getQuestionText());
  }

  @Test
  @DisplayName("tests resetting editing")
  void testResetEditing() {
    factory.resetEditing();
    assertEquals(-1, factory.getEditingIndex());
    assertTrue(factory.getCurrentQuestion().isEmpty());
    factory.removeCurrentQuestion();
    Quiz quiz = factory.createQuiz("Alphabet").orElseThrow();
    List<Question> questions = quiz.getQuestions();
    assertEquals(3, questions.size());
  }
}
