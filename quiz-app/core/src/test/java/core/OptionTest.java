package core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Tests for the Option class. */
class OptionTest {

  @Test
  @DisplayName("Tests creation and getters")
  void testQuestionCreationAndGetters() {
    UUID id = UUID.randomUUID();
    String optText = "hellothere";
    Option opt = new Option(optText, id);
    assertEquals(optText, opt.getText());
    assertEquals(id, opt.getId());
    opt = new Option(optText);
    assertEquals(optText, opt.getText());
  }

  @Test
  @DisplayName("Tests invalid args to constructor")
  void testInvalidArgs() {
    UUID dummyId = UUID.randomUUID();
    // Test name
    assertThrows(NullPointerException.class, () -> new Option(null));
    assertThrows(NullPointerException.class, () -> new Option(null, dummyId));
    assertThrows(IllegalArgumentException.class, () -> new Option(""));
    assertThrows(IllegalArgumentException.class, () -> new Option("", dummyId));
    // Test id
    assertThrows(NullPointerException.class, () -> new Option("hellothere", null));
  }

  @Test
  @DisplayName("Test equals and hash methods")
  void testEqualsAndHash() {
    Option[] dummyOptions = DummyQuizData.getDummyOptionArray(2);
    Option dummyOption = dummyOptions[0];
    assertTrue(dummyOption.equals(dummyOption));
    assertFalse(dummyOption.equals(null));
    assertFalse(dummyOption.equals(""));
    assertFalse(dummyOption.equals(dummyOptions[1]));

    Option idDummyOption = new Option(dummyOption.getText());
    assertFalse(dummyOption.equals(idDummyOption));

    assertEquals(dummyOption.hashCode(), dummyOption.hashCode());
    assertNotEquals(dummyOption.hashCode(), dummyOptions[1].hashCode());
    assertNotEquals(dummyOption.hashCode(), idDummyOption.hashCode());
  }
}
