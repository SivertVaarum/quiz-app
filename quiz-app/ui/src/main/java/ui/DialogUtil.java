package ui;

import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;

/** Static helper class for displaying alerts. */
public class DialogUtil {
  private DialogUtil() {}

  /**
   * Displays a modal alert dialog with the specified type, title, and content text.
   *
   * @param type the AlertType (e.g., ERROR, WARNING)
   * @param title the title of the alert
   * @param content the content text to display
   */
  public static void showAlert(AlertType type, String title, String content) {
    Alert alert = new Alert(type);
    alert.setTitle(title);
    alert.setContentText(content);
    alert.setHeaderText(null);
    alert.show();
  }
}
