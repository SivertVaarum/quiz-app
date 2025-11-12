// <Grok 4>

package ui.pages.create;

import client.logic.QuizFactory;
import java.net.URL;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.Set;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import ui.Controller;
import ui.DialogUtil;
import ui.Main;
import ui.pages.picker.QuizPickerLauncher;

/**
 * Handles the creation of a quiz list with QuizFactory, and then passes it to QuizPicker for final
 * naming.
 */
public class CreateQuizController implements Controller, Initializable {

  @FXML private TextField quizNameField;
  @FXML private TextArea questionTextArea;
  @FXML private TextField option1Field;
  @FXML private TextField option2Field;
  @FXML private TextField option3Field;
  @FXML private TextField option4Field;
  @FXML private RadioButton rb1;
  @FXML private RadioButton rb2;
  @FXML private RadioButton rb3;
  @FXML private RadioButton rb4;
  @FXML private ListView<String> questionsList;
  @FXML private Button addQuestionButton;
  @FXML private Button saveButton;
  @FXML private Button removeButton;

  private CreateQuizViewHelper viewHelper;
  private QuizFactory factory;

  /**
   * Initializes the controller after FXML injection. Sets default values, configures the view
   * logic, creates a new factory, and adds a listener for list selection changes to toggle editing
   * mode.
   *
   * @param location (unused) the location used to resolve relative paths for the root object
   * @param resources (unused) the resources used to localize the root object
   */
  // <\Grok 4>
  @Override
  public void initialize(URL location, ResourceBundle resources) {
    removeButton.setVisible(false);

    var options = Arrays.asList(option1Field, option2Field, option3Field, option4Field);
    var radioButtons = Arrays.asList(rb1, rb2, rb3, rb4);

    viewHelper = new CreateQuizViewHelper(options, radioButtons, removeButton, addQuestionButton);
    factory = new QuizFactory();
    var selection = questionsList.getSelectionModel();
    selection
        .selectedItemProperty()
        .addListener((unused1, unused2, newValue) -> editingIndexChanged(newValue == null));
  }

  /**
   * Validates and cleans question inputs. Returns empty Optional on error (with alert shown).
   *
   * @return Optional of cleaned options and correct index if valid
   */
  private Optional<ValidatedQuestionInput> validateAndCleanQuestion(
      String questionText, String[] optionTexts, int correctIndex) {
    if (questionText.isEmpty()) {
      DialogUtil.showAlert(Alert.AlertType.ERROR, "Error", "Question text is empty");
      return Optional.empty();
    }

    long nonEmptyCount = Arrays.stream(optionTexts).filter(s -> !s.isEmpty()).count();
    if (nonEmptyCount < 2) {
      DialogUtil.showAlert(Alert.AlertType.ERROR, "Error", "At least 2 options must have text.");
      return Optional.empty();
    }

    if (optionTexts[correctIndex].isEmpty()) {
      DialogUtil.showAlert(
          Alert.AlertType.WARNING, "Answer cannot be empty", "Answer cannot be empty");
      return Optional.empty();
    }

    String[] cleaned = Arrays.stream(optionTexts).filter(s -> !s.isEmpty()).toArray(String[]::new);

    Set<String> unique = new HashSet<>(Arrays.asList(cleaned));
    if (unique.size() != cleaned.length) {
      DialogUtil.showAlert(Alert.AlertType.WARNING, "Error", "Two options cannot be identical");
      return Optional.empty();
    }

    // Map correctIndex to new cleaned array index (since we filter empties)
    int adjustedCorrectIndex = 0;
    for (int i = 0; i <= correctIndex; i++) {
      if (!optionTexts[i].isEmpty()) {
        adjustedCorrectIndex++;
      }
    }
    adjustedCorrectIndex--; // Adjust for 0-based

    return Optional.of(new ValidatedQuestionInput(questionText, cleaned, adjustedCorrectIndex));
  }

  // Simple record for return value
  record ValidatedQuestionInput(String text, String[] options, int correctIndex) {}

  // <Grok 4>
  /**
   * Handles changes in the selected question in the list view. Clears editing mode if no item is
   * selected; otherwise, loads the selected question into the UI fields and enables update/remove
   * buttons.
   *
   * @param noneSelected true if no question is selected, false otherwise
   */
  // <\Grok 4>
  private void editingIndexChanged(boolean noneSelected) {
    if (noneSelected) {
      clearEditingMode();
      return;
    }
    int newIndex = questionsList.getSelectionModel().getSelectedIndex();
    factory.setEditingIndex(newIndex);
    factory
        .getCurrentQuestion()
        .ifPresent(
            q -> {
              questionTextArea.setText(q.getQuestionText());
              viewHelper.loadQuestion(q);
            });
    addQuestionButton.setText("Update Question");
    removeButton.setVisible(true);
  }

  // <Grok 4>
  /**
   * Handles the "Add Question" button click. Validates the question text and options, determines
   * the correct answer, adds the question in the factory, refreshes the list, and clears the form.
   *
   * @param event the action event from the button click
   */
  @FXML
  public void handleAddQuestion(ActionEvent event) {
    String questionText = questionTextArea.getText().trim();
    String[] optionTexts = viewHelper.getOptionTexts();
    int correctIndex = viewHelper.getCorrectIndex();

    Optional<ValidatedQuestionInput> validated =
        validateAndCleanQuestion(questionText, optionTexts, correctIndex);
    if (validated.isEmpty()) {
      return;
    }

    ValidatedQuestionInput input = validated.get();
    factory.addQuestion(input.text(), input.options(), input.correctIndex());
    updateListView();
    clearEditingMode();
    questionsList.getSelectionModel().clearSelection();
  }

  /**
   * Handles the "Remove Question" button click. Removes the currently selected question from the
   * factory, refreshes the list, and clears the editing mode.
   */
  // </Grok 4>
  @FXML
  public void handleRemoveQuestion() {
    factory.removeCurrentQuestion();
    // <Grok 4>
    updateListView();
    clearEditingMode();
    questionsList.getSelectionModel().clearSelection();
  }

  // <\Grok 4>
  /** Handles the "Save Quiz" button click. Calls the QuizPickerLauncher. Goes home if success */
  @FXML
  public void handleSaveQuiz() {

    boolean result = QuizPickerLauncher.createQuiz(saveButton.getScene().getWindow(), factory);
    if (!result) {
      return;
    }

    handleBack();
  }

  /** Handles when user clicks back button and moves to HomePage. */
  @FXML
  public void handleBack() {
    Main.setPage(Main.Page.Home);
  }

  // <Grok 4>
  /**
   * Clears the editing mode by resetting the factory, clearing UI fields, and resetting the add
   * button text.
   */
  // <\Grok 4>
  private void clearEditingMode() {
    factory.resetEditing();
    viewHelper.clearEditingMode();
    questionTextArea.clear();
    viewHelper.clearFields();
  }

  // <Grok 4>
  /**
   * Updates the questions list view by clearing it and repopulating with current questions from the
   * factory.
   */
  private void updateListView() {
    questionsList.getItems().clear();
    // <\Grok 4>
    factory.forEachQuestion(
        q -> {
          questionsList.getItems().add(q.getQuestionText());
        });
  }
}
// <\Grok 4>
