package ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mockStatic;

import java.io.IOException;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.testfx.framework.junit5.ApplicationTest;
import ui.pages.HomeController;
import ui.pages.create.CreateQuizController;
import ui.pages.picker.QuizPickerLauncher;

/** Tests the CreateQuiz.fxml + CreateQuizController.java + CreateQuizViewHelper.java. */
@DisplayName("CreateQuizTest")
class CreateQuizTest extends ApplicationTest {
  MockedStatic<QuizPickerLauncher> quizPicker;
  Button saveButton;
  Button addQuestionButton;
  Button removeButton;
  ListView<String> questionsList;
  TextArea questionTextArea;
  TextField optionField1;
  TextField optionField2;
  TextField optionField3;
  TextField optionField4;
  TextField[] optionArray;
  RadioButton[] radioButtons;

  @Override
  public void start(Stage stage) throws IOException {
    quizPicker = mockStatic(QuizPickerLauncher.class);
    quizPicker
        .when(() -> QuizPickerLauncher.createQuiz(any(), any()))
        .thenReturn(false, false, true);
    Main.setup();
    stage.setScene(Main.getScene());
    stage.show();
    Controller controller = Main.getController();
    assertInstanceOf(HomeController.class, controller);
  }

  @BeforeEach
  void navigateToCreateQuizScreen() {
    clickOn("#createButton");
    assertInstanceOf(CreateQuizController.class, Main.getController());
    initFields();
  }

  @Test
  @DisplayName("monotest")
  void monotest() throws Exception {
    // try to add empty question
    clickAddQuestion();
    sleep(200);
    clickOn("OK");
    assertEquals(0, questionsList.getItems().size());

    // 2. it tries to add a question with 3 empty options
    fillQuestion("Empty options");
    fillOptions(new String[] {"one"});
    clickOn("#option1Field");
    write("1");
    // options 2,3,4 empty
    clickAddQuestion();

    sleep(200);
    clickOn("OK");
    assertEquals(0, questionsList.getItems().size());

    // Now add a proper question to proceed
    fillOptions(new String[] {"1", "2", "3"});
    clickAddQuestion();

    assertEquals(1, questionsList.getItems().size());

    // try add question with empty correct option
    fillQuestion("blah");
    fillOptions(new String[] {"h", "t"});
    clickRadioButton(3);
    clickAddQuestion();
    clickOn("OK");
    assertEquals(1, questionsList.getItems().size());

    // try add question with two identical options
    fillQuestion("blah");
    fillOptions(new String[] {"h", "h"});
    clickRadioButton(1);
    clickAddQuestion();
    clickOn("OK");
    assertEquals(1, questionsList.getItems().size());

    // Add a question
    fillQuestion("b");
    fillOptions();
    clickRadioButton(4);
    clickAddQuestion();

    // Add a question
    fillQuestion("a");
    fillOptions();
    clickRadioButton(4);
    clickAddQuestion();

    // Verify the question was added to the list
    assertEquals(3, questionsList.getItems().size());
    assertEquals("b", questionsList.getItems().get(1));
    assertEquals("a", questionsList.getItems().get(2));

    // Select the question for editing/removal
    clickOn("b");
    interact(
        () -> {
          optionField1.clear();
        });
    clickOn("#option1Field");
    write("42");
    clickAddQuestion();

    clickOn("b");
    clickRemoveButton();

    // Verify the list has 2 questions left
    assertEquals(2, questionsList.getItems().size());
    assertEquals("a", questionsList.getItems().get(1));

    // 4. tries to create quiz without any questions
    clickOn("a");
    clickRemoveButton();
    // Remove the other one if any, but assuming the first test one is "Question
    // with empty options"
    clickOn(questionsList.getItems().get(0));
    clickRemoveButton();
    assertEquals(0, questionsList.getItems().size());

    clickSaveButton();

    // Verify still in create mode
    assertInstanceOf(CreateQuizController.class, Main.getController());

    // 3. tries to save quiz with questions but cancel
    // Add a question
    fillQuestion("T");
    fillOptions();
    clickRadioButton(1);
    clickAddQuestion();

    assertEquals(1, questionsList.getItems().size());

    // will fail due to mock
    clickSaveButton();
    // Verify still in create mode
    assertInstanceOf(CreateQuizController.class, Main.getController());

    // Click save again to test empty name
    clickSaveButton();

    // Verify back to home after save
    assertInstanceOf(HomeController.class, Main.getController());
  }

  @AfterEach
  void closeMock() {
    quizPicker.close();
  }

  private void initFields() {
    saveButton = lookup("#saveButton").query();
    removeButton = lookup("#removeButton").query();
    addQuestionButton = lookup("#addQuestionButton").query();
    questionsList = lookup("#questionsList").query();
    questionTextArea = lookup("#questionTextArea").query();
    optionField1 = lookup("#option1Field").query();
    optionField2 = lookup("#option2Field").query();
    optionField3 = lookup("#option3Field").query();
    optionField4 = lookup("#option4Field").query();
    optionArray = new TextField[] {optionField1, optionField2, optionField3, optionField4};
    radioButtons = new RadioButton[4];
    for (int i = 1; i <= radioButtons.length; i++) {
      radioButtons[i - 1] = lookup("#rb" + i).query();
    }
  }

  private void clickAddQuestion() {
    interact(addQuestionButton::fire);
  }

  private void clickRemoveButton() {
    interact(removeButton::fire);
  }

  private void clickSaveButton() {
    interact(saveButton::fire);
  }

  private void fillOptions(String[] texts) {
    interact(
        () -> {
          for (int i = 0; i < texts.length; i++) {
            optionArray[i].setText(texts[i]);
          }
        });
  }

  private void fillOptions() {
    fillOptions(new String[] {"1", "2", "3", "4"});
  }

  private void fillQuestion(String text) {
    interact(
        () -> {
          questionTextArea.setText(text);
        });
  }

  private void clickRadioButton(int i) {
    interact(radioButtons[i - 1]::fire);
  }
}
