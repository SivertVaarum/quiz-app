package core;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

// <Grok 4>
/** Represents a quiz containing a list of questions and a name. */
// <\Grok 4>
public class Quiz implements Iterable<Question>, Serializable {
  private final List<Question> questions;
  private final String name;

  // <Grok 4>
  /**
   * Constructs a Quiz with the specified questions and name.
   *
   * @param questions the list of questions in the quiz
   * @param name the name of the quiz
   */
  @JsonCreator
  public Quiz(
      @JsonProperty("questions") List<Question> questions, @JsonProperty("name") String name) {
    // <\Grok 4>
    Objects.requireNonNull(questions);
    Objects.requireNonNull(name);
    questions.stream().forEach(Objects::requireNonNull);

    if (name.isEmpty()) {
      throw new IllegalArgumentException("Quiz name can't be empty");
    }

    this.questions = List.copyOf(questions);
    this.name = name;
  }

  // <Grok 4>
  /**
   * Gets the name of the quiz.
   *
   * @return the quiz name
   */
  // <\Grok 4>
  public String getName() {
    return name;
  }

  // <Grok 4>
  /**
   * Returns an iterator over the quiz's questions.
   *
   * @return an iterator for the questions
   */
  // <\Grok 4>
  @Override
  public Iterator<Question> iterator() {
    return questions.iterator();
  }

  // <Grok 4>
  /**
   * Gets an immutable copy of the quiz's questions.
   *
   * @return a list of questions
   */
  // <\Grok 4>
  public List<Question> getQuestions() {
    return List.copyOf(questions);
  }
}
