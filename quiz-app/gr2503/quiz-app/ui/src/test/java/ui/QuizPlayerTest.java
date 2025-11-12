package ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mockStatic;

import client.logic.QuizSession;
import core.DummyQuizData;
import core.Option;
import core.Question;
import core.Quiz;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.testfx.framework.junit5.ApplicationTest;
import ui.pages.HomeController;
import ui.pages.picker.QuizPickerLauncher;
import ui.pages.player.QuizPlayerController;

/** Tests the QuizPlayer.fxml + QuizPlayerController.java + QuizPlayerViewHelper.java. */
@DisplayName("QuizPlayerTest")
class QuizPlayerTest extends ApplicationTest {
  MockedStatic<QuizPickerLauncher> quizPicker;
  Quiz dummyQuiz;
  Label feedbackLabel;
  Button nextButton;
  final List<Button> answerButtons = new ArrayList<>();
  final Random rand = new Random();
  final String correctString = "Correct!";
  final String wrongString = "Wrong!";

  @Override
  public void start(Stage stage) throws IOException {
    dummyQuiz = DummyQuizData.getDummyQuiz();
    quizPicker = mockStatic(QuizPickerLauncher.class);
    quizPicker.when(() -> QuizPickerLauncher.getQuiz(any())).thenReturn(Optional.of(dummyQuiz));

    Main.setup();
    stage.setScene(Main.getScene());
    stage.show();
    Controller controller = Main.getController();
    assertInstanceOf(HomeController.class, controller);
  }

  @BeforeEach
  void navigateToPlayQuiz() {
    clickOn("#loadButton");
    assertInstanceOf(QuizPlayerController.class, Main.getController());
    initFields();
  }

  @Test
  void monotest() {
    assertNotEquals(correctString, feedbackLabel.getText());
    assertNotEquals(wrongString, feedbackLabel.getText());

    double correctPercent = rand.nextDouble();
    int amount = QuizSession.getInstance().getTotalQuestions();
    int amountCorrect = (int) (amount * correctPercent);
    for (int i = 0; i < amount; i++) {
      clickAnswer(i < amountCorrect);
    }

    Label finalAnswer = lookup("#questionHeader").query();
    int totalScore = amount * 100;
    int correctScore = amountCorrect * 100;
    boolean correct = finalAnswer.getText().contains(correctScore + "/" + totalScore);
    assertTrue(correct);
    interact(nextButton::fire);

    assertInstanceOf(HomeController.class, Main.getController());
  }

  @AfterEach
  void closeMock() {
    quizPicker.close();
  }

  private void initFields() {
    feedbackLabel = lookup("#feedback").query();
    nextButton = lookup("#nextButton").query();
    for (int i = 1; i < 5; i++) {
      answerButtons.add(lookup("#answer" + i).query());
    }
  }

  private void clickAnswerElement(int index) {
    interact(
        () -> {
          answerButtons.get(index).fire();
        });
  }

  private void clickAnswer(boolean correct) {
    Question question = QuizSession.getInstance().getCurrentQuestion();
    Option[] options = question.getOptions();
    Option correctOption = question.getCorrectOption();
    int index = 0;
    for (int i = 0; i < options.length; i++) {
      if ((correctOption != options[i]) ^ correct) { // ^ = XOR
        index = i;
        break;
      }
    }
    clickAnswerElement(index);
    assertEquals(correct ? correctString : wrongString, feedbackLabel.getText());

    interact(nextButton::fire);
  }
}
