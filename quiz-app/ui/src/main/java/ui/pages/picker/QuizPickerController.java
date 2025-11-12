// <Grok 4>

package ui.pages.picker;

import client.logic.RemoteQuizAccess;
import core.Quiz;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import ui.DialogUtil;

/**
 * Controller for the custom QuizPicker.fxml dialog. Handles load, delete (list selection) and save
 * (name input) modes for selecting or creating quizzes in the remote. Returns the selected/created
 * quiz via a quizName property after dialog close.
 */
public class QuizPickerController implements Initializable {

  @FXML private Label titleLabel;
  @FXML private VBox loadVbox;
  @FXML private ListView<String> quizList;
  @FXML private VBox saveVbox;
  @FXML private TextField quizNameField;
  @FXML private Button selectButton;
  @FXML private Button cancelButton;
  @FXML private Label selectLabel;

  /** The mode that the picker is in. */
  public enum Mode {
    CREATE,
    GET,
    DELETE;

    public boolean isCreateMode() {
      return this == CREATE;
    }
  }

  /** Indicating whether the dialog is in save mode, get mode or delete mode . */
  private Mode mode;

  /** The dialog stage for setting owner and modality. */
  private Stage stage;

  // </Grok 4>
  private RemoteQuizAccess remote;

  // <Grok 4>

  /** The quizName of the quiz selected, containing the selected or empty if canceled. */
  private Optional<String> quizName = Optional.empty();

  /**
   * Constructs controller with remote object.
   *
   * @param remote the remote access object used for calling server
   */
  @SuppressFBWarnings(
      value = "EI_EXPOSE_REP2",
      justification = "It is fine, no way to copy the remote")
  public QuizPickerController(RemoteQuizAccess remote, Mode mode) {
    this.remote = remote;
    this.mode = mode;
  }

  /**
   * {@inheritDoc}
   *
   * <p>Initializes the controller after FXML injection. Defaults to load mode and updates the UI
   * accordingly.
   *
   * @param location the location used to resolve relative paths for the root object, or {@code
   *     null}
   * @param resources the resources used to localize the root object, or {@code null}
   */
  @Override
  public void initialize(URL location, ResourceBundle resources) {
    // Add listener for selection to prefill text field in save mode
    quizList
        .getSelectionModel()
        .selectedItemProperty()
        .addListener(
            (observable, oldValue, newValue) -> {
              if (newValue != null && mode == Mode.CREATE) {
                quizNameField.setText(newValue);
              }
            });

    updateUi();
  }

  // </Grok 4>
  /** Gets the quiz object from the server. */
  public Optional<Quiz> getRemoteQuiz() {
    if (quizName.isPresent()) {
      try {
        Quiz quiz = remote.getRemoteQuiz(quizName.get());
        return Optional.ofNullable(quiz);
      } catch (IOException e) {
        String msg =
            switch (e.getMessage()) {
              case "Connection refused" -> "Server is offline—check if it's running.";
              case "Not found" -> "Quiz not found on server.";
              default -> "Network error: " + e.getMessage();
            };
        DialogUtil.showAlert(AlertType.ERROR, "Load Failed", msg);
        return Optional.empty();
      }
    }
    return Optional.empty();
  }

  /**
   * Puts the Quiz object in the server.
   *
   * @param quiz The Quiz you want to add. Cannot be empty
   * @return true if successful and false otherwise
   */
  public boolean saveRemoteQuiz(Quiz quiz) {
    Objects.requireNonNull(quiz);

    // if quizName is present it means it will be overwritten by this new quiz
    List<String> existingNames;
    try {
      existingNames = remote.getQuizNamesRemote();
    } catch (IOException e) {
      return false;
    }

    boolean exists = existingNames.contains(quiz.getName());

    if (exists) {
      // Confirm overwrite
      Alert confirmAlert = new Alert(AlertType.CONFIRMATION);
      confirmAlert.setTitle("Overwrite Existing Quiz");
      confirmAlert.setHeaderText(null);
      confirmAlert.setContentText("Quiz '" + quizName + "' already exists. Overwrite it?");
      confirmAlert.initOwner(stage); // Modal on dialog
      Optional<ButtonType> result = confirmAlert.showAndWait();
      if (result.isEmpty() || result.get() != ButtonType.OK) {
        return false; // Canceled
      }
    }

    Optional<Integer> status;
    try {
      status = remote.saveRemoteQuiz(quiz);
    } catch (IOException e) {
      return false;
    }
    if (status.isPresent()) {
      DialogUtil.showAlert(
          Alert.AlertType.ERROR, "Error", "Failed to create quiz: " + status.get());
    }
    DialogUtil.showAlert(AlertType.INFORMATION, "Create Quiz Status", "Success! Quiz created");
    return status.isEmpty();
  }

  /**
   * Calls remote and deletes the selected quiz.
   *
   * @return boolean true when successfully deleted and false
   */
  public boolean deleteRemoteQuiz() {
    if (this.quizName.isEmpty()) {
      throw new IllegalStateException("quizName is empty when calling deleteRemoteQuiz");
    }

    Optional<Integer> status = Optional.empty();
    try {
      remote.deleteRemoteQuiz(quizName.get());
    } catch (IOException e) {
      return false;
    }
    if (status.isPresent()) {
      DialogUtil.showAlert(
          AlertType.WARNING,
          "QuizPickerController.deleteRemoteQuiz Failed",
          "Failed to delete quiz with HTTP kode: " + status.get());
      return false;
    }
    DialogUtil.showAlert(AlertType.INFORMATION, "Delete Quiz Status", "Success! Quiz deleted");
    return true;
  }

  private String getTitle() {
    switch (mode) {
      case CREATE:
        return "Create Quiz";
      case DELETE:
        return "Delete Quiz";
      case GET:
        return "Get Quiz";
      default:
        throw new IllegalStateException("Not all modes are covered");
    }
  }

  // <Grok 4>
  /**
   * Updates the UI elements based on the current mode (save or load). Configures visibility of
   * load/save sections, button texts, and initializes mode-specific content.
   */
  private void updateUi() {
    titleLabel.setText(getTitle());
    if (selectLabel != null) { // Set text based on create mode
      selectLabel.setText(mode.isCreateMode() ? "(Optional) Select a quiz:" : "Select a quiz:");
    }
    loadVbox.setVisible(true); // Always show list (for selection in load, browsing in save)
    saveVbox.setVisible(mode.isCreateMode()); // Text field only in save mode
    if (mode.isCreateMode()) {
      quizNameField.setText(""); // Start empty; selection will prefill
    }
    try {
      updateQuizList();
    } catch (IOException e) {
      DialogUtil.showAlert(
          AlertType.ERROR, "Could not fetch quizzes", "Check that the server is running");
    }
  }

  /**
   * Sets the dialog stage for owner and modality purposes.
   *
   * @param stage the stage to set
   */
  @SuppressFBWarnings(
      value = "EI_EXPOSE_REP2",
      justification = "JavaFX Stage is intentionally shared for dialog ownership and modality.")
  public void setStage(Stage stage) {
    this.stage = stage;
  }

  /**
   * Retrieves the quizName of the file selection after the dialog is closed.
   *
   * @return an Optional containing the selected or created Quiz, or empty if the operation was
   *     canceled
   */
  public Optional<String> getQuizName() {
    return quizName;
  }

  /**
   * Sets the quizName of the quiz selection.
   *
   * @param newResult the Optional containing the Quiz to set, or empty for no quizName
   */
  private void setQuizName(Optional<String> newResult) {
    this.quizName = newResult;
  }

  /**
   * Handles the selection action (Open in load mode, Save in save mode). Validates input based on
   * mode, sets the quizName, and closes the dialog. Shows an error alert if validation fails.
   */
  @FXML
  private void handleSelect() {

    // if add quiz mode
    if (mode == Mode.CREATE) {
      String name = quizNameField.getText().trim();
      if (name.isEmpty()) {
        DialogUtil.showAlert(AlertType.ERROR, "Error", "Quiz name cannot be empty.");
        return;
      }
      setQuizName(Optional.of(name));
    } else {
      String name = quizList.getSelectionModel().getSelectedItem();
      if (name == null) {
        DialogUtil.showAlert(AlertType.ERROR, "Error", "No quiz selected.");
        return;
      }
      setQuizName(Optional.of(name));
    }

    handleCancel();
  }

  /** Handles the cancel action by closing the dialog without setting a quizName. */
  @FXML
  private void handleCancel() {
    stage.close();
  }

  /**
   * Gets all quizzes stored on the remote, and loads them into the listView.
   *
   * @throws IOException possibly throws IOException from RemoteQuizAccess.getQuizNamesRemote
   */
  // </Grok 4>
  private void updateQuizList() throws IOException {
    quizList.getItems().clear();
    List<String> quizNames = this.remote.getQuizNamesRemote();
    for (String name : quizNames) {
      quizList.getItems().add(name);
    }
  }
}
