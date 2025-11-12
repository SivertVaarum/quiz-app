package persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import core.DummyQuizData;
import core.Quiz;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.api.io.TempDir;

/** Tests for the QuizStorage class. */
class QuizStorageTest {

  @TempDir Path tempDir; // is removed automatically

  private QuizStorage storage;

  private <T extends Throwable> void batchAssertThrow(Class<T> exception, Executable... actions) {
    for (Executable action : actions) {
      assertThrows(exception, action);
    }
  }

  @BeforeEach
  void setUp() {
    storage = new QuizStorage(tempDir.toFile());
  }

  private void testLoadQuiz(Quiz quiz, int quizAmount) {
    List<String> nameList = storage.getQuizNameList();
    assertTrue(nameList.contains(quiz.getName()));
    assertEquals(quizAmount, nameList.size());

    // Load
    Quiz loadedQuiz = storage.getQuiz(quiz.getName()).get();

    // Assert equality
    assertEquals(quiz.getName(), loadedQuiz.getName());
    assertEquals(quiz.getQuestions(), loadedQuiz.getQuestions());
  }

  @Test
  void saveAndLoadTest() throws IOException {
    List<String> nameList = storage.getQuizNameList();
    assertTrue(nameList.isEmpty());

    Quiz dummyQuiz = DummyQuizData.getDummyQuiz();
    storage.save(dummyQuiz);
    testLoadQuiz(dummyQuiz, 1);
    nameList = storage.getQuizNameList();

    Quiz dummyQuiz2 = new Quiz(DummyQuizData.getDummyQuestionList(), "Not dummy quiz");
    storage.save(dummyQuiz2);

    testLoadQuiz(dummyQuiz2, 2);

    nameList = storage.getQuizNameList();
    assertTrue(nameList.contains(dummyQuiz.getName()));

    storage.delete(dummyQuiz.getName());

    Optional<Quiz> empty = storage.getQuiz(dummyQuiz.getName());
    assertTrue(empty.isEmpty());

    testLoadQuiz(dummyQuiz2, 1);
  }

  @Test
  @DisplayName("test illegal arguments")
  void testIllegalArguments() throws IOException {
    File nonExistingDir = new File("does_not_exist_please_dont_create");
    File notDir = File.createTempFile("test", ".json", tempDir.toFile());
    batchAssertThrow(
        IllegalArgumentException.class,
        () -> new QuizStorage(notDir),
        () -> new QuizStorage(nonExistingDir));
  }

  @Test
  @DisplayName("test null arguments")
  void testNullArguments() {
    batchAssertThrow(
        NullPointerException.class,
        () -> new QuizStorage(null),
        () -> storage.getQuiz(null),
        () -> storage.delete(null),
        () -> storage.load(null),
        () -> storage.save(null));
  }

  @Test
  @DisplayName("Test saving duplicates")
  void loadNonExistentFileThrows() throws IOException {
    Quiz dummyQuiz = DummyQuizData.getDummyQuiz();
    storage.save(dummyQuiz);
    testLoadQuiz(dummyQuiz, 1);

    storage.save(dummyQuiz);
    testLoadQuiz(dummyQuiz, 1);

    Quiz dummyQuiz2 = new Quiz(DummyQuizData.getDummyQuestionList(), dummyQuiz.getName());
    storage.save(dummyQuiz2);

    testLoadQuiz(dummyQuiz2, 1);
  }

  @Test
  @DisplayName("Test non existant quiz")
  void testNonExistingQuiz() {
    String randString = UUID.randomUUID().toString();
    assertTrue(storage.getQuiz(randString).isEmpty());
    assertThrows(IOException.class, () -> storage.delete(randString));
  }

  @Test
  @DisplayName("Test protected load method")
  void testLoadMethod() throws IOException {
    File notExist = new File(UUID.randomUUID().toString() + ".json");
    assertTrue(storage.load(notExist).isEmpty());

    File directory = tempDir.toFile();
    assertTrue(storage.load(directory).isEmpty());

    File hidden = new File(directory, ".hidden.json");
    hidden.createNewFile();
    assertTrue(storage.load(hidden).isEmpty());

    File notJson = new File(directory, "file.jso");
    notJson.createNewFile();
    assertTrue(storage.load(notJson).isEmpty());

    File incorrectJson = new File(directory, "incorrect.json");
    incorrectJson.createNewFile();
    try (FileWriter writer = new FileWriter(incorrectJson)) {
      // <Chatgpt-4>
      writer.write("{\"key\": \"value\"}");
      // </Chatgpt-4>
    }
    assertTrue(storage.load(incorrectJson).isEmpty());
  }

  @Test
  @DisplayName("Test initing from existing data")
  void testInitData() throws IOException {
    Quiz dummyQuiz1 = DummyQuizData.getDummyQuiz();
    Quiz dummyQuiz2 = DummyQuizData.getDummyQuiz();

    storage.save(dummyQuiz1);
    storage.save(dummyQuiz2);

    QuizStorage newStorage = new QuizStorage(tempDir.toFile());

    Quiz loadQuiz1 = newStorage.getQuiz(dummyQuiz1.getName()).get();
    assertEquals(dummyQuiz1.getName(), loadQuiz1.getName());
    assertEquals(dummyQuiz1.getQuestions(), loadQuiz1.getQuestions());

    Quiz loadQuiz2 = newStorage.getQuiz(dummyQuiz2.getName()).get();
    assertEquals(dummyQuiz2.getName(), loadQuiz2.getName());
    assertEquals(dummyQuiz2.getQuestions(), loadQuiz2.getQuestions());
  }
}
