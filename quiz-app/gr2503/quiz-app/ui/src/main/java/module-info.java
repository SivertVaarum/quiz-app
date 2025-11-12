module quiz.ui {
  requires quiz.core;
  requires quiz.client.logic;
  requires javafx.controls;
  requires javafx.fxml;
  requires javafx.graphics;
  requires static com.github.spotbugs.annotations;

  exports ui;

  // opens ui to javafx.graphics;
  opens ui to
      javafx.fxml;
  opens ui.pages to
      javafx.fxml;
  opens ui.pages.create to
      javafx.fxml;
  opens ui.pages.picker to
      javafx.fxml;
  opens ui.pages.player to
      javafx.fxml;
}
