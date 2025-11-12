package ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import client.logic.QuizFactory;
import client.logic.QuizSession;
import client.logic.RemoteQuizAccess;
import core.DummyQuizData;
import core.Quiz;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Optional;
import javafx.application.Platform;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.util.WaitForAsyncUtils;
import ui.pages.HomeController;
import ui.pages.picker.QuizPickerLauncher;

/** Tests the QuizPicker.fxml + QuizPickerController.java + QuizPickerUtil.java. */
@DisplayName("QuizPickerTest")
class QuizPickerTest extends ApplicationTest {

  private RemoteQuizAccess remote;
  private Window window;
  private QuizFactory factory;
  private Quiz dummyQuiz;

  @Override
  public void start(Stage stage) throws Exception {
    Main.setup();
    stage.setScene(Main.getScene());
    stage.show();
    window = stage;
    mockRemote();
    factory = new QuizFactory();
    factory.addQuestion("hello", new String[] {"hel", "lo"}, 0);
    dummyQuiz = DummyQuizData.getDummyQuiz();
  }

  @Test
  @DisplayName("Test create quiz cancel")
  void testCreateQuizCancel() throws IOException {
    mockReturnList();
    testScreen(
        () -> {
          assertFalse(QuizPickerLauncher.createQuiz(window, factory));
        });

    clickOn("#quizNameField");
    write(dummyQuiz.getName());
    clickOn("#selectButton");
    clickOn("Cancel"); // Dissaprove the "Overwrite Quiz" alert
    verify(remote, never()).saveRemoteQuiz(any());
  }

  @Test
  @DisplayName("Test create quiz success")
  void testCreateQuizSuccess() throws IOException {
    mockReturnList();
    testScreen(
        () -> {
          assertTrue(QuizPickerLauncher.createQuiz(window, factory));
        });

    when(remote.saveRemoteQuiz(any())).thenReturn(Optional.empty());
    clickOn("#quizNameField");
    write(dummyQuiz.getName());
    clickOn("#selectButton");
    clickOn("OK"); // Approve the "Overwrite Quiz" alert
    clickOn("OK"); // Success screen afterwards
    verify(remote).saveRemoteQuiz(any());
  }

  @Test
  @DisplayName("Test delete quiz success")
  void testDeleteQuizSuccess() throws IOException {
    mockReturnList();
    clickOn("#deleteButton");
    when(remote.deleteRemoteQuiz(any())).thenReturn(Optional.empty());
    clickOn("#deleteButton");
    clickOn(dummyQuiz.getName());
    clickOn("#selectButton");
    verify(remote).deleteRemoteQuiz(dummyQuiz.getName());
    clickOn("OK"); // Success alert
  }

  @Test
  @DisplayName("Test getting quiz success")
  void testGetQuizSuccess() throws IOException {
    // try to get quiz
    mockReturnList();
    testScreen(
        () -> {
          Quiz returnedQuiz = QuizPickerLauncher.getQuiz(window).get();
          assertEquals(dummyQuiz.getName(), returnedQuiz.getName());
          assertEquals(dummyQuiz.getQuestions(), returnedQuiz.getQuestions());
        });
    clickOn(dummyQuiz.getName());
    when(remote.getRemoteQuiz(dummyQuiz.getName())).thenReturn(dummyQuiz);
    clickOn("#selectButton");
  }

  @Test
  @DisplayName("Test getting quiz cancel")
  void testGetQuizCancel() throws IOException {
    mockReturnList();
    clickOn("#loadButton");
    clickOn("#cancelButton");
    assertInstanceOf(HomeController.class, Main.getController());
    assertEquals(null, QuizSession.getInstance().getCurrentQuestion());
  }

  @Test
  @DisplayName("Test no selection")
  void testNoSelection() throws IOException {
    mockReturnList();
    testScreen(
        () -> {
          assertFalse(QuizPickerLauncher.deleteQuiz(window));
        });
    clickOn("#selectButton");
    clickOn("OK");
    clickOn("#cancelButton");
    testScreen(
        () -> {
          assertTrue(QuizPickerLauncher.getQuiz(window).isEmpty());
        });
    clickOn("#selectButton");
    clickOn("OK");
    clickOn("#cancelButton");
  }

  @Test
  @DisplayName("Test empty quiz name")
  void testEmptyQuizName() throws IOException {
    mockReturnList();
    testScreen(
        () -> {
          assertFalse(QuizPickerLauncher.createQuiz(window, factory));
        });
    clickOn("#selectButton");
    clickOn("OK");
    clickOn("#cancelButton");
    verify(remote, never()).saveRemoteQuiz(any());
  }

  @Test
  @DisplayName("Test passing null args")
  void testNullArgs() {
    batchAssertThrow(
        NullPointerException.class,
        () -> QuizPickerLauncher.createQuiz(window, null),
        () -> QuizPickerLauncher.createQuiz(null, factory),
        () -> QuizPickerLauncher.deleteQuiz(null),
        () -> QuizPickerLauncher.getQuiz(null));
  }

  private void mockRemote() throws Exception {
    // Create mock
    remote = mock(RemoteQuizAccess.class);
    // Inspired by this:
    // https://stackoverflow.com/questions/1196192/how-to-read-the-value-of-a-private-field-from-a-different-class-in-java
    Field field = QuizPickerLauncher.class.getDeclaredField("remote");
    field.setAccessible(true);
    field.set(null, remote);
  }

  private void testScreen(Runnable runnable) {
    Platform.runLater(runnable);
    // waits for javafx to update
    WaitForAsyncUtils.waitForFxEvents();
  }

  private void mockReturnList() throws IOException {
    mockReturnList("quizt tetueta heuthp%%%", dummyQuiz.getName(), "Quiz2");
  }

  private void mockReturnList(String... list) throws IOException {
    when(remote.getQuizNamesRemote()).thenReturn(Arrays.asList(list));
  }

  private <T extends Throwable> void batchAssertThrow(Class<T> exception, Executable... actions) {
    for (Executable action : actions) {
      assertThrows(exception, action);
    }
  }
}
