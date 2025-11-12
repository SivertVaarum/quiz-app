package rest;

import java.io.File;
import net.harawata.appdirs.AppDirs;
import net.harawata.appdirs.AppDirsFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import persistence.QuizStorage;

/** Spring configuration class for the Quiz Backend REST application. */
@Configuration
public class QuizBackendConfiguration {
  private static final String APP_NAME = "QuizApp";
  private static final String SAVE_DIR = "quiz-archive";

  /** Creates and manages a singleton bean for file based storage. */
  @Bean
  public QuizStorage quizStorage() {
    AppDirs appDirs = AppDirsFactory.getInstance();
    String appDir = appDirs.getUserDataDir(APP_NAME, null, null);
    File dir = new File(appDir + "/" + SAVE_DIR);
    if (!dir.exists()) {
      boolean success = dir.mkdirs();
      if (!success) {
        throw new IllegalStateException("Can't create save dir");
      }
    }
    return new QuizStorage(dir);
  }
}
