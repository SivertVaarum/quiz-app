package core;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

// <Grok 4>
/** Represents a quiz question with a text, a correct option ID, and an array of options. */
// <\Grok 4>
public class Question implements Serializable {
  private final String questionText;
  private final UUID correctOptionId;
  private final Option[] options;

  // <Grok 4>
  /**
   * Constructs a Question with the specified text, correct option ID, and options.
   *
   * @param questionText the question text
   * @param correctOptionId the UUID of the correct option
   * @param options the array of possible options
   */
  public Question(
      @JsonProperty("questionText") String questionText,
      @JsonProperty("correctOptionId") UUID correctOptionId,
      @JsonProperty("options") Option[] options) {
    // <\Grok 4>

    Objects.requireNonNull(questionText);
    Objects.requireNonNull(correctOptionId);
    Objects.requireNonNull(options);

    if (questionText.isEmpty()) {
      throw new IllegalArgumentException("questionText can't be empty");
    }
    if (options.length > 4) {
      throw new IllegalArgumentException("Length of options can't be greater than 4");
    }
    if (options.length < 2) {
      throw new IllegalArgumentException("Options must be at least 2");
    }

    Set<String> optionTexts = new HashSet<>();
    Set<UUID> optionIds = new HashSet<>();
    for (var option : options) {
      Objects.requireNonNull(option);
      if (optionTexts.contains(option.getText())) {
        throw new IllegalArgumentException("Two options can't have the same text in question");
      }
      if (optionIds.contains(option.getId())) {
        throw new IllegalArgumentException("Two options can't have the same id in question");
      }
      optionTexts.add(option.getText());
      optionIds.add(option.getId());
    }

    if (!optionIds.contains(correctOptionId)) {
      throw new IllegalArgumentException("None of the options have the correct option id");
    }

    this.questionText = questionText;
    this.correctOptionId = correctOptionId;
    this.options = Arrays.copyOf(options, options.length);
  }

  // <Grok 4>
  /**
   * Gets the correct option for this question.
   *
   * @return the correct Option
   * @throws IllegalStateException if no option matches the correctOptionId
   */
  // <\Grok 4>
  @JsonIgnore
  public Option getCorrectOption() {
    for (Option option : options) {
      if (option.getId().equals(correctOptionId)) {
        return option;
      }
    }
    throw new IllegalStateException("No correct option in correct options");
  }

  // <Grok 4>
  /**
   * Gets the UUID of the correct option.
   *
   * @return the correct option's UUID
   */
  // <\Grok 4>
  public UUID getCorrectOptionId() {
    return correctOptionId;
  }

  // <Grok 4>
  /**
   * Gets a copy of the options array.
   *
   * @return an array of options
   */
  // <\Grok 4>
  public Option[] getOptions() {
    return Arrays.copyOf(options, options.length);
  }

  // <Grok 4>
  /**
   * Gets the question text.
   *
   * @return the question text
   */
  // <\Grok 4>
  public String getQuestionText() {
    return questionText;
  }

  /**
   * Checks if option array contains the given id.
   *
   * @param id the id to check
   * @return true if option array contains the id
   */
  public boolean containsOptionId(UUID id) {
    return Arrays.stream(options).map(opt -> opt.getId()).anyMatch(optId -> optId.equals(id));
  }

  @Override
  public boolean equals(Object object) {
    if (object == null) {
      return false;
    }
    if (object.getClass() != this.getClass()) {
      return false;
    }
    Question question = (Question) object;
    if (!question.questionText.equals(this.questionText)) {
      return false;
    }
    if (!question.correctOptionId.equals(this.correctOptionId)) {
      return false;
    }
    if (!Arrays.equals(question.getOptions(), this.getOptions())) {
      return false;
    }
    return true;
  }

  @Override
  public int hashCode() {
    return Objects.hash(questionText, correctOptionId, options);
  }
}
