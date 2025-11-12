package ui.pages.player;

import client.logic.QuizSession;
import core.Option;
import core.Question;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.util.List;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

// <Grok 4>
/**
 * A utility class for rendering the view components of a quiz player in a JavaFX application. This
 * helper manages the display of questions, answer options, feedback, and navigation buttons.
 */
// <\Grok 4>
public class QuizPlayerViewHelper {

  // <Grok 4>
  /** The list of buttons representing answer options in the quiz. */
  // <\Grok 4>
  private final List<Button> answerButtons;

  // <Grok 4>
  /** The label displaying the current question text. */
  // <\Grok 4>
  private final Label questionLabel;

  // <Grok 4>
  /** The label displaying feedback on the user's answer (e.g., "Correct!" or "Wrong!"). */
  // <\Grok 4>
  private final Label feedbackLabel;

  // <Grok 4>
  /** The button for proceeding to the next question or finishing the quiz. */
  // <\Grok 4>
  private final Button nextButton;

  /** Label for points for last question. */
  private final Label pointsLabel;

  /** QuizSession. */
  private QuizSession session;

  private static final int OPTION_COUNT = 4;

  // <Grok 4>
  /**
   * Constructs a new QuizPlayerViewHelper with the provided view components.
   *
   * @param answerButtons the list of buttons for answer options
   * @param questionLabel the label for displaying the question
   * @param feedbackLabel the label for displaying feedback
   * @param nextButton the button for navigation
   */
  // <\Grok 4>
  @SuppressFBWarnings(
      value = "EI_EXPOSE_REP2",
      justification = "JavaFX controls are intentionally shared, viewhelper mutates them by design")
  public QuizPlayerViewHelper(
      List<Button> answerButtons,
      Label questionLabel,
      Label feedbackLabel,
      Button nextButton,
      Label pointsLabel) {
    this.answerButtons = answerButtons;
    this.questionLabel = questionLabel;
    this.feedbackLabel = feedbackLabel;
    this.nextButton = nextButton;
    this.pointsLabel = pointsLabel;
    this.session = QuizSession.getInstance();
  }

  // <Grok 4>
  /**
   * Renders the answer buttons based on the provided options. Populates buttons with option text
   * and IDs, and disables them if the question has been answered. Excess buttons (beyond the number
   * of options) are cleared and disabled.
   *
   * @param options the array of answer options to display
   * @param answered whether the question has already been answered (disables buttons if true)
   */
  // <\Grok 4>
  public void renderAnswerButtons(Option[] options, boolean answered) {
    if (answerButtons.size() != OPTION_COUNT) {
      throw new IllegalStateException("answerButtons.size() is not OPTION_COUNT: " + OPTION_COUNT);
    }
    for (int i = 0; i < answerButtons.size(); i++) {
      Button button = answerButtons.get(i);
      if (i < options.length) {
        // fill out option info
        Option option = options[i];
        button.setText(option.getText());
        button.setUserData(option.getId());
        button.setDisable(answered);
      } else {
        // no option available for button
        button.setText("");
        button.setUserData(null);
        button.setDisable(true);
      }
    }
  }

  // <Grok 4>
  /**
   * Renders the view when the quiz is completed. Updates the question label with the final score,
   * disables all answer buttons, changes the next button text to "Back to Home" and makes it
   * visible, and clears the feedback label.
   *
   * @param score the user's score
   * @param total the total number of questions
   */
  // <\Grok 4>
  public void renderFinished(int score, int total) {
    questionLabel.setText(
        "Quiz completed! You got " + score + "/" + total * QuizSession.pointsPerQuestion);
    for (var button : answerButtons) {
      button.setDisable(true);
    }
    nextButton.setText("Back to Home");
    nextButton.setVisible(true);
    feedbackLabel.setText("");
    feedbackLabel.getStyleClass().removeAll("correct", "incorrect");
  }

  // <Grok 4>
  /**
   * Renders feedback in the feedback label based on whether the question was answered and if it was
   * correct. Clears any existing styles and text if not answered. Applies appropriate text and CSS
   * styles ("correct" or "incorrect") if answered.
   *
   * @param answered whether the question has been answered
   * @param isCorrect whether the answer was correct
   */
  // <\Grok 4>
  public void renderFeedbackLabel(boolean answered, boolean isCorrect) {
    feedbackLabel.getStyleClass().removeAll("correct", "incorrect"); // clear the styles
    if (!answered) {
      feedbackLabel.setText("");
      return;
    }
    if (isCorrect) {
      feedbackLabel.setText("Correct!");
      feedbackLabel.getStyleClass().add("correct");
    } else {
      feedbackLabel.setText("Wrong!");
      feedbackLabel.getStyleClass().add("incorrect");
    }
    pointsLabel.setText("+ " + String.valueOf(session.getScoreIncrement()));
  }

  // <Grok 4>
  /**
   * Renders the current question in the question label.
   *
   * @param question the question to display
   */
  // <\Grok 4>
  public void renderQuestionLabel(Question question) {
    questionLabel.setText(question.getQuestionText());
  }

  // <Grok 4>
  /**
   * Renders the next button based on whether the question has been answered. Sets the button text
   * to "→" and makes it visible only if answered.
   *
   * @param answered whether the question has been answered
   */
  // <\Grok 4>
  public void renderNextButton(boolean answered) {
    nextButton.setText("→");
    nextButton.setVisible(answered);
  }
}
