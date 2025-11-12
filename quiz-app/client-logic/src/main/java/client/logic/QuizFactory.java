package client.logic;

import core.Option;
import core.Question;
import core.Quiz;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;

// <Grok 4>
/**
 * Factory class for building quizzes by managing a collection of questions. Supports adding,
 * editing, removing questions, and creating a final Quiz object. Uses an editing index to track the
 * currently edited question (-1 for adding new).
 */
// </Grok 4>
public class QuizFactory {
  // <Grok 4>
  /** List of questions in the quiz being built. */
  // </Grok 4>
  private List<Question> questions = new ArrayList<>();

  // <Grok 4>
  /** Index of the question currently being edited. -1 indicates a new question is being added. */
  // </Grok 4>
  private int editingIndex = -1; // -1 when adding question

  // <Grok 4>
  /**
   * Returns the index of the currently editing question.
   *
   * @return the editing index, or -1 if adding a new question
   */
  // </Grok 4>
  public int getEditingIndex() {
    return editingIndex;
  }

  // <Grok 4>
  /**
   * Sets the index of the question to edit. Throws an exception if the index is out of bounds.
   *
   * @param newIndex the index of the question to edit
   * @throws IllegalArgumentException if the index is negative or >= questions.size()
   */
  // </Grok 4>
  public void setEditingIndex(int newIndex) {
    if (newIndex < 0 || newIndex >= questions.size()) {
      throw new IllegalArgumentException("Index out of range");
    }
    this.editingIndex = newIndex;
  }

  // <Grok 4>
  /**
   * Returns the currently editing question, if any.
   *
   * @return an Optional containing the current Question, or empty if adding a new one
   */
  // </Grok 4>
  public Optional<Question> getCurrentQuestion() {
    if (editingIndex == -1) {
      return Optional.empty();
    } else {
      return Optional.of(questions.get(editingIndex));
    }
  }

  // <Grok 4>
  /**
   * Adds or updates a question with the given text, options, and correct index. Assumes 2-4
   * options. Generates UUIDs for options automatically.
   *
   * @param questionText the text of the question
   * @param optionTexts array of 2-4 option texts
   * @param correctIndex the index (0-3) of the correct option
   */
  // </Grok 4>
  public void addQuestion(String questionText, String[] optionTexts, int correctIndex) {
    Objects.requireNonNull(questionText);
    Objects.requireNonNull(optionTexts);

    if (questionText.isEmpty()) {
      throw new IllegalArgumentException("Question text can't be empty");
    }

    if (correctIndex < 0 || correctIndex >= optionTexts.length) {
      throw new IllegalArgumentException("correctIndex is out of range");
    }

    // Create options with IDs
    Option[] options = new Option[optionTexts.length];
    for (int i = 0; i < optionTexts.length; i++) {
      String optionText = optionTexts[i];
      Objects.requireNonNull(optionText);
      if (optionText.isEmpty()) {
        throw new IllegalArgumentException("One option has an empty text");
      }
      options[i] = new Option(optionText);
    }
    UUID correctId = options[correctIndex].getId();
    addQuestion(new Question(questionText, correctId, options));
  }

  // <Grok 4>
  /**
   * Internal method to add or update the current question in the list. If editing an existing
   * question, replaces it; otherwise, appends a new one.
   *
   * @param newQuestion the Question to add or update
   */
  // </Grok 4>
  private void addQuestion(Question newQuestion) {
    Objects.requireNonNull(newQuestion);
    if (editingIndex >= 0) {
      questions.set(editingIndex, newQuestion);
    } else {
      questions.add(newQuestion);
    }
  }

  // <Grok 4>
  /** Resets the editing state to adding a new question. */
  // </Grok 4>
  public void resetEditing() {
    editingIndex = -1;
  }

  // <Grok 4>
  /**
   * Removes the currently editing question from the list. Does nothing if no question is being
   * edited (editingIndex == -1).
   */
  // </Grok 4>
  public void removeCurrentQuestion() {
    if (editingIndex == -1) {
      return;
    }
    questions.remove(editingIndex);
    editingIndex = -1; // must set it to -1 since the current index is removed
  }

  // <Grok 4>
  /**
   * Applies the given consumer to each question in the list.
   *
   * @param consumer the Consumer to apply to each Question
   */
  // </Grok 4>
  public void forEachQuestion(Consumer<Question> consumer) {
    Objects.requireNonNull(consumer);
    questions.stream().forEach(consumer);
  }

  // <Grok 4>
  /**
   * Creates a new Quiz from the current questions list. Returns empty if no questions are present.
   *
   * @param name the name of the quiz
   * @return an Optional containing the new Quiz, or empty if no questions
   * @throws NullPointerException if name is null
   */
  // </Grok 4>
  public Optional<Quiz> createQuiz(String name) {
    Objects.requireNonNull(name);
    if (name.isEmpty()) {
      throw new IllegalArgumentException("Quiz name can't be empty");
    }
    if (questions.size() == 0) {
      throw new IllegalStateException("Quiz cannot have no questions");
    }
    return Optional.of(new Quiz(questions, name));
  }
}
