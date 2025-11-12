package ui.pages.picker;

import client.logic.QuizFactory;
import client.logic.RemoteQuizAccess;
import core.Quiz;
import java.io.IOException;
import java.util.Objects;
import java.util.Optional;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import ui.DialogUtil;

/**
 * The interface for other code sections to open the Quiz picker. There are three modes: Create, Get
 * and Delete.
 */
public class QuizPickerLauncher {
  private QuizPickerLauncher() {}

  private static RemoteQuizAccess remote = new RemoteQuizAccess();

  // <Grok 4>
  /**
   * Shows the custom file picker dialog.
   *
   * @param window the parent window
   * @param mode the mode for the picker
   * @param title the dialog title
   * @return the controller instance after dialog closes (use getResult() to retrieve selected file)
   */
  private static QuizPickerController showCustomPicker(
      Window window, QuizPickerController.Mode mode, String title) {
    Objects.requireNonNull(window);
    Objects.requireNonNull(title);

    String resource = "/QuizPicker.fxml";
    FXMLLoader fxmlLoader = new FXMLLoader(QuizPickerLauncher.class.getResource(resource));

    // Manually create and set controller to avoid potential instantiation issues
    // via FXML
    QuizPickerController controller = new QuizPickerController(remote, mode);
    fxmlLoader.setController(controller);

    Stage stage = new Stage();
    stage.initModality(Modality.WINDOW_MODAL);
    stage.initOwner(window);
    controller.setStage(stage);

    Parent root;
    try {
      root = fxmlLoader.load();
    } catch (IOException e) {
      throw new RuntimeException("Fxml file not found, app is corrupt");
    }

    Scene scene = new Scene(root, 400, 300);
    stage.setScene(scene);
    stage.setTitle(title);
    stage.showAndWait();

    return controller;
  }

  // <\Grok 4>
  /**
   * Will open a quiz picker dialog and when you sellect a quiz and enter ok it will fetch that quiz
   * and return it.
   */
  public static Optional<Quiz> getQuiz(Window window) {
    Objects.requireNonNull(window);

    QuizPickerController controller =
        showCustomPicker(window, QuizPickerController.Mode.GET, "Load Quiz");
    Optional<Quiz> quiz = controller.getRemoteQuiz();
    return quiz;
  }

  /**
   * Opens the custom file picker dialog to create or overwrite quiz in ther server. The user must
   * confirm the filename; if canceled, returns false
   *
   * @param window the parent window for the dialog (non-null recommended to avoid errors)
   * @param quizFactory a complete factory for creating a quiz. Only needs the name of the quiz to
   *     be created, which will be provided by the QuizPicker
   * @return boolean indicating success
   */
  public static boolean createQuiz(Window window, QuizFactory quizFactory) {
    Objects.requireNonNull(window);
    Objects.requireNonNull(quizFactory);

    QuizPickerController controller =
        showCustomPicker(window, QuizPickerController.Mode.CREATE, "Save Quiz");

    Optional<String> quizName = controller.getQuizName();
    if (quizName.isEmpty()) {
      return false;
    }

    try {
      Optional<Quiz> quiz = quizFactory.createQuiz(quizName.get());
      return controller.saveRemoteQuiz(quiz.get());
    } catch (IllegalArgumentException e) {
      DialogUtil.showAlert(
          Alert.AlertType.ERROR, "Error", "QuizFactory.createQuiz failed: " + e.getMessage());
      return false;
    }
  }

  /**
   * Opens Quiz Picker dialog and after you have sellected a quiz and pressed OK it will deleted the
   * quiz.
   */
  public static boolean deleteQuiz(Window window) {
    Objects.requireNonNull(window);

    QuizPickerController controller =
        showCustomPicker(window, QuizPickerController.Mode.DELETE, "Delete Quiz");
    Optional<String> quizName = controller.getQuizName();
    if (quizName.isEmpty()) {
      System.out.println("No quiz selected in Quiz Picker popup");
      return false;
    } else {
      boolean status = controller.deleteRemoteQuiz();
      return status;
    }
  }
}
