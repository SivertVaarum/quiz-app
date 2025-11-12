package ui.pages;

import client.logic.QuizSession;
import core.Quiz;
import java.util.Optional;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import ui.Controller;
import ui.Main;
import ui.pages.picker.QuizPickerLauncher;

// <Grok 4>
/**
 * Controller for the home view of the quiz application. Handles user interactions for loading
 * existing quizzes and going to screen to create new ones. This class is responsible for managing
 * the file selection dialog for loading quizzes and transitioning between views using the Main
 * class's setRoot method.
 */
// <\Grok 4>
public class HomeController implements Controller {

  // <Grok 4>
  /**
   * The load button in the FXML layout. This button triggers the quiz loading functionality when
   * clicked.
   */
  // <\Grok 4>
  @FXML private Button loadButton;

  // <Grok 4>
  /** The singleton instance of the quiz session. Provides access to the application's quiz state */
  // <\Grok 4>
  private final QuizSession session = QuizSession.getInstance();

  // <Grok 4>
  /**
   * Handles the event when the user clicks the load quiz button. Opens a file dialog to select a
   * JSON quiz file, loads it into the quiz session, and navigates to the quiz player view.
   */
  // <\Grok 4>
  @FXML
  public void handleLoadQuiz() {
    Optional<Quiz> selectedQuiz = QuizPickerLauncher.getQuiz(loadButton.getScene().getWindow());
    if (selectedQuiz.isEmpty()) {
      return;
    }
    session.setQuiz(selectedQuiz.get());
    Main.setPage(Main.Page.QuizPlayer);
  }

  // <Grok 4>
  /**
   * Handles the event when the user clicks the create quiz button. Navigates to the create quiz
   * view. Error handling for IO exceptions prints stack traces for now.
   */
  // <\Grok 4>
  @FXML
  public void handleCreateQuiz() {
    Main.setPage(Main.Page.CreateQuiz);
  }

  /**
   * Delete Quiz button. It will open a quiz picker window so that you can choose which you want to
   * delete.
   */
  @FXML
  public void handleDeleteQuiz() {
    QuizPickerLauncher.deleteQuiz(loadButton.getScene().getWindow());
  }
}
