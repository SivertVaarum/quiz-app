package persistence;

import core.Quiz;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

/** Handles loading and saving Quiz objects to/from JSON files. */
public class QuizStorage {
  private final ObjectMapper mapper = new ObjectMapper();
  private final List<Quiz> quizList;
  private final Map<String, String> quizFileMap;
  private final File savePath;

  /**
   * Creates a storage that persists Quiz objects as JSON files under the given directory.
   *
   * @param savePath the base directory to read from and write to
   * @throws NullPointerException if savePath is null
   * @throws IllegalArgumentException if savePath is not a directory or cannot be read
   */
  public QuizStorage(File savePath) {
    Objects.requireNonNull(savePath);

    if (!savePath.isDirectory()) {
      throw new IllegalArgumentException("Save path must be a directory");
    }
    this.savePath = savePath;
    File[] files = savePath.listFiles();
    if (files == null) {
      throw new IllegalArgumentException("Invalid save directory, can't read it");
    }
    this.quizList = new ArrayList<>();
    this.quizFileMap = new HashMap<>();
    for (File file : files) {
      Optional<Quiz> quiz = load(file);
      quiz.ifPresent(
          q -> {
            String name = q.getName();
            if (quizFileMap.containsKey(name)) {
              throw new IllegalStateException(
                  "You cannot have two quizzes with the name "
                      + name
                      + ". Found in files "
                      + quizFileMap.get(name)
                      + " and "
                      + file.getName());
            }
            quizList.add(q);
            quizFileMap.put(q.getName(), file.getName());
          });
    }
  }

  /**
   * Gets the name of all quizzes.
   *
   * @return list of all quiz names
   */
  public List<String> getQuizNameList() {
    return quizList.stream().map(q -> q.getName()).distinct().toList();
  }

  /**
   * Get the Quiz object by name.
   *
   * @param name Name of quiz you want
   * @return returns the Quiz object if exists or empty Optional if it doesn't exist
   */
  public Optional<Quiz> getQuiz(String name) {
    Objects.requireNonNull(name);
    return quizList.stream().filter(q -> q.getName().equals(name)).findFirst();
  }

  /**
   * Saves a Quiz to a file, upserting if it already exists by name (overwrites file and updates
   * in-memory list/map).
   *
   * @param quiz the Quiz to save
   * @throws IOException if an I/O error occurs
   */
  public void save(Quiz quiz) throws IOException {
    Objects.requireNonNull(quiz);

    UUID id = UUID.randomUUID();
    File filePath = new File(savePath, id + ".json");

    try {
      mapper.writeValue(filePath, quiz);
    } catch (JacksonException e) {
      throw new IOException(e);
    }

    String name = quiz.getName();
    Optional<Quiz> existingQuiz = getQuiz(name);
    if (existingQuiz.isPresent()) {
      try {
        delete(name);
      } catch (IOException e) {
        if (!filePath.delete()) {
          throw new IOException(
              "Failed to delete file after save error: " + filePath.getAbsolutePath());
        }
        throw e;
      }
    }

    quizFileMap.put(name, filePath.getName());
    quizList.add(quiz);
  }

  /** Delete quiz file. */
  public void delete(String name) throws IOException {
    Optional<Quiz> quiz = getQuiz(name);
    if (quiz.isEmpty()) {
      throw new IOException("quiz with name " + name + " doesn't exist to be deleted");
    }
    File filePath = new File(savePath, quizFileMap.get(name));
    if (!filePath.delete()) {
      throw new IOException("Failed to delete file: " + filePath.getAbsolutePath());
    }
    quizList.removeIf(q -> q.getName().equals(name));
    quizFileMap.remove(name);
  }

  /**
   * Loads a Quiz from a file with the specified filename.
   *
   * @param file the name of the file to load from
   * @return the loaded Quiz
   */
  protected Optional<Quiz> load(File file) {
    Objects.requireNonNull(file);
    if (!file.exists()) {
      return Optional.empty();
    }
    if (file.isDirectory() || file.isHidden()) {
      return Optional.empty();
    }
    if (!file.getName().endsWith(".json")) {
      return Optional.empty();
    }
    try {
      return Optional.of(mapper.readValue(file, Quiz.class));
    } catch (JacksonException e) {
      return Optional.empty();
    }
  }
}
