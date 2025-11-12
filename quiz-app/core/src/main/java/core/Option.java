package core;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

// <Grok 4>
/** Represents an option for a quiz question, with a text string and a unique identifier. */
public class Option implements Serializable {
  private final String text;
  private final UUID id;

  // </Grok 4>

  // <Grok 4>
  /**
   * Constructs an Option with the specified text and ID.
   *
   * @param text the text of the option
   * @param id the unique identifier for the option
   */
  @JsonCreator
  public Option(@JsonProperty("text") String text, @JsonProperty("id") UUID id) {
    // </Grok 4>
    Objects.requireNonNull(id);
    Objects.requireNonNull(text);
    if (text.isEmpty()) {
      throw new IllegalArgumentException("Option text can't be empty");
    }
    this.text = text;
    this.id = id;
  }

  // <Grok 4>
  /**
   * Constructs an Option with the specified text and a random UUID.
   *
   * @param text the text of the option
   */
  // </Grok 4>
  public Option(String text) {
    this(text, UUID.randomUUID());
  }

  // <Grok 4>
  /**
   * Gets the text of the option.
   *
   * @return the option text
   */
  // </Grok 4>
  public String getText() {
    return text;
  }

  // <Grok 4>
  /**
   * Gets the unique identifier of the option.
   *
   * @return the option's UUID
   */
  // </Grok 4>
  public UUID getId() {
    return id;
  }

  @Override
  public boolean equals(Object object) {
    if (object == null) {
      return false;
    }
    if (object.getClass() != this.getClass()) {
      return false;
    }
    Option option = (Option) object;
    return option.id.equals(this.id);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id);
  }
}
