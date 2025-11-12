package ui.pages.player;

import client.logic.QuizSession;
import core.Option;
import core.Question;
import java.net.URL;
import java.util.Arrays;
import java.util.List;
import java.util.ResourceBundle;
import java.util.UUID;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import ui.Controller;
import ui.Main;

// <Grok 4>
/**
 * Controller for the quiz player view in the JavaFX application. Manages user interactions for
 * answering questions and navigating through the quiz. Uses a view helper to render UI components
 * based on the quiz session state.
 */
// <\Grok 4>
public class QuizPlayerController implements Controller, Initializable {
  // <Grok 4>
  /** The label displaying the current question text. */
  // <\Grok 4>
  @FXML private Label questionLabel;

  // <Grok 4>
  /** The label displaying feedback on the user's answer (e.g., "Correct!" or "Wrong!"). */
  // <\Grok 4>
  @FXML private Label feedbackLabel;

  /** Label for points for last question. */
  @FXML private Label pointsLabel;

  // <Grok 4>
  /** The first answer option button. */
  // <\Grok 4>
  @FXML private Button answer1;

  // <Grok 4>
  /** The second answer option button. */
  // <\Grok 4>
  @FXML private Button answer2;

  // <Grok 4>
  /** The third answer option button. */
  // <\Grok 4>
  @FXML private Button answer3;

  // <Grok 4>
  /** The fourth answer option button. */
  // <\Grok 4>
  @FXML private Button answer4;

  // <Grok 4>
  /** The button for proceeding to the next question or finishing the quiz. */
  // <\Grok 4>
  @FXML private Button nextButton;

  // <Grok 4>
  /** The singleton quiz session managing the current quiz state. */
  // <\Grok 4>
  private final QuizSession session = QuizSession.getInstance();

  // <Grok 4>
  /** Helper for rendering the view components. */
  // <\Grok 4>
  private QuizPlayerViewHelper viewHelper = null;

  // <Grok 4>
  /**
   * Flag indicating if the current question has been answered. Could make a view controller later
   * if state becomes too much.
   */
  // <\Grok 4>
  private boolean answered = false;

  // <Grok 4>
  /**
   * Initializes the controller after FXML loading. Sets up the view helper with UI components and
   * renders the initial state.
   *
   * @param location the location used to resolve relative paths for the root object
   * @param resources the resources used to localize the root object
   */
  // <\Grok 4>
  @Override
  public void initialize(URL location, ResourceBundle resources) {
    List<Button> answerButtons = Arrays.asList(answer1, answer2, answer3, answer4);
    this.viewHelper =
        new QuizPlayerViewHelper(
            answerButtons, questionLabel, feedbackLabel, nextButton, pointsLabel);
    render();
  }

  // <Grok 4>
  /**
   * Handles the action event when an answer button is clicked. Submits the selected answer to the
   * session if not already answered.
   *
   * @param event the action event
   */
  // <\Grok 4>
  @FXML
  public void handleAnswer(ActionEvent event) {
    if (answered) {
      return;
    }
    answered = true;

    // Extract the id
    Button selectedButton = (Button) event.getSource();
    UUID selectedId = (UUID) selectedButton.getUserData();
    if (selectedId == null) {
      return;
    }

    session.submitAnswer(selectedId);

    render();
  }

  // <Grok 4>
  /**
   * Handles the action event when the next button is clicked. Proceeds to the next question or
   * returns to home if quiz is finished.
   */
  // <\Grok 4>
  @FXML
  public void handleNext() {
    if (session.isFinished()) {
      Main.setPage(Main.Page.Home);
      return;
    }
    session.nextQuestion();
    pointsLabel.setText(null);
    answered = false;
    render();
  }

  // <Grok 4>
  /**
   * Renders the current state of the quiz in the UI. Handles both ongoing questions and finished
   * quiz states.
   */
  // <\Grok 4>
  private void render() {
    Question currentQuestion = session.getCurrentQuestion();

    if (session.isFinished()) {
      viewHelper.renderFinished(session.getCurrentScore(), session.getTotalQuestions());
      return;
    }

    Option[] options = currentQuestion.getOptions();
    viewHelper.renderAnswerButtons(options, answered);

    viewHelper.renderFeedbackLabel(answered, session.isCorrect());

    viewHelper.renderQuestionLabel(currentQuestion);
    viewHelper.renderNextButton(answered);
  }
}
