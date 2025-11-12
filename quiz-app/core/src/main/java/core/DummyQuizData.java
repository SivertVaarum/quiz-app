package core;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;

/**
 * Class for generating dummy data for tests. Can create dummy Option array, Question, Question List
 * and Quiz.
 */
public class DummyQuizData {
  private DummyQuizData() {}

  private static Random rand = new Random();

  public static final String optionPrefix = "This is option ";
  public static final String questionText = "Dummy question ";

  /**
   * Creates a dummy array of options with texts: `optionPrefix` + pos.
   *
   * @param length of the option array to generate
   * @return an Option array
   */
  public static Option[] getDummyOptionArray(int length) {
    Option[] options = new Option[length];
    for (int i = 0; i < length; i++) {
      options[i] = new Option(optionPrefix + i + rand.nextInt());
    }
    return options;
  }

  /**
   * Creates a dummy question with `questionText` as questionText, has 2-4 options.
   *
   * @return a Question
   */
  public static Question getDummyQuestion() {
    return getDummyQuestion(DummyQuizData.questionText);
  }

  /**
   * Creates a dummy question, has 2-4 options.
   *
   * @param questionText the questionText to pass to Question
   * @return a Question
   */
  public static Question getDummyQuestion(String questionText) {
    Option[] options = getDummyOptionArray(rand.nextInt(2, 5));
    UUID correctOptionId = options[rand.nextInt(options.length)].getId();
    return new Question(questionText, correctOptionId, options);
  }

  /**
   * Creates a dummy list of 1-20 questions with `questionText` + pos as questionText.
   *
   * @return a List of Question
   */
  public static List<Question> getDummyQuestionList() {
    int length = rand.nextInt(1, 20);
    return getDummyQuestionList(length);
  }

  /**
   * Creates a dummy list of questions with `questionText` + pos as questionText.
   *
   * @param length of the question list
   * @return a List of Question
   */
  public static List<Question> getDummyQuestionList(int length) {
    List<Question> questions = new ArrayList<>();
    for (int i = 0; i < length; i++) {
      questions.add(getDummyQuestion(questionText + i));
    }
    return questions;
  }

  /**
   * Creates a dummy quiz with 1-20 questions with random name.
   *
   * @return a Quiz
   */
  public static Quiz getDummyQuiz() {
    String quizName = UUID.randomUUID().toString();
    return new Quiz(getDummyQuestionList(), quizName);
  }
}
