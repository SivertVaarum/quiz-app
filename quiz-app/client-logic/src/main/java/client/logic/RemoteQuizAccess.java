package client.logic;

import core.Quiz;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.Reader;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import tools.jackson.databind.ObjectMapper;

/**
 * A utility class for remote access to quizzes via HTTP. This class handles CRUD operations
 * (Create, Read, Update, Delete) for quizzes by making HTTP requests to a backend server at the
 * configured base URI. It uses Jackson for JSON serialization/deserialization.
 */
public class RemoteQuizAccess {

  private static final String quizEndpoint = "quizzes";

  private final URI baseUri;
  private final ObjectMapper mapper = new ObjectMapper();

  private static final int CONNECTION_TIMEOUT_MILLI_SECONDS = 5000;

  /**
   * Constructs a new RemoteQuizAccess instance with the default base URI. The default URI is
   * http://localhost:8080/. If the URI is invalid, an IllegalStateException is thrown.
   */
  public RemoteQuizAccess() {
    try {
      this.baseUri = new URI("http://localhost:8080/");
    } catch (URISyntaxException e) {
      throw new IllegalStateException("Error in config for base url");
    }
  }

  /**
   * Retrieves a list of all quiz names available on the remote server.
   *
   * @return A list of quiz names as strings.
   * @throws IOException If an I/O error occurs, including HTTP errors.
   */
  public List<String> getQuizNamesRemote() throws IOException {
    URL url = getQuizzesUrl();
    HttpURLConnection connection = openConnection(url, "GET");

    int status = connection.getResponseCode();
    if (status != HttpURLConnection.HTTP_OK) {
      throw new IOException("HTTP error code: " + status);
    }

    List<String> quizNames = readData(connection, List.class);
    connection.disconnect();
    return quizNames;
  }

  /**
   * Fetches a specific quiz from the remote server by its name.
   *
   * @param quizName The name of the quiz to retrieve. Must not be null or empty.
   * @return The Quiz object if found.
   * @throws IllegalArgumentException If quizName is null or empty.
   * @throws IOException If an I/O error occurs, including HTTP errors.
   */
  public Quiz getRemoteQuiz(String quizName) throws IOException {
    Objects.requireNonNull(quizName);
    if (quizName.isEmpty()) {
      throw new IllegalArgumentException("Quiz name can't be empyt in request");
    }

    URL url = getQuizUrl(quizName);
    HttpURLConnection connection = openConnection(url, "GET");

    int status = connection.getResponseCode();
    if (status != HttpURLConnection.HTTP_OK) {
      throw new IOException("HTTP error code: " + status);
    }

    Quiz quiz = readData(connection, Quiz.class);
    connection.disconnect();
    return quiz;
  }

  /**
   * Updates or creates a quiz on the remote server using a PUT request.
   *
   * @param quiz The Quiz object to send. Must not be null.
   * @return An Optional containing the HTTP status code if the request failed (non-2xx), or empty
   *     if successful.
   * @throws IllegalArgumentException If quiz is null.
   * @throws IOException If an I/O error occurs.
   */
  public Optional<Integer> saveRemoteQuiz(Quiz quiz) throws IOException {
    Objects.requireNonNull(quiz, "quiz cannot be null");
    if (quiz.getName() == null || quiz.getName().isEmpty()) {
      throw new IllegalArgumentException("Quiz name cannot be null or empty");
    }

    URL url = getQuizUrl(quiz.getName());
    HttpURLConnection connection = openConnection(url, "PUT");

    sendData(connection, quiz);

    return closeConnection(connection);
  }

  /**
   * Deletes a quiz from the remote server by its name using a DELETE request.
   *
   * @param quizName The name of the quiz to delete. Must not be null or empty.
   * @return An Optional containing the HTTP status code if the request failed (non-2xx), or empty
   *     if successful.
   * @throws IllegalArgumentException If quizName is null or empty.
   * @throws IOException If an I/O error occurs.
   */
  public Optional<Integer> deleteRemoteQuiz(String quizName) throws IOException {
    Objects.requireNonNull(quizName, "quizName cannot be null");
    if (quizName.isEmpty()) {
      throw new IllegalArgumentException("quizName cannot be empty");
    }

    URL url = getQuizUrl(quizName);
    HttpURLConnection connection = openConnection(url, "DELETE");

    return closeConnection(connection);
  }

  /**
   * Constructs the URL for the quizzes endpoint (list of quizzes).
   *
   * @return The full URL for the quizzes endpoint.
   * @throws IllegalStateException If URL construction fails due to configuration issues.
   */
  private URL getQuizzesUrl() {
    try {
      return baseUri.resolve(quizEndpoint).toURL();
    } catch (MalformedURLException e) {
      throw new IllegalStateException("Error in config for quizzes endpoint");
    }
  }

  /**
   * Constructs the URL for a specific quiz by name.
   *
   * @param name The name of the quiz.
   * @return The full URL for the specific quiz.
   * @throws IllegalStateException If URL construction fails.
   */
  private URL getQuizUrl(String name) {
    String encodedName = URLEncoder.encode(name, StandardCharsets.UTF_8);
    encodedName = encodedName.replace("+", "%20");
    try {
      URI encodedUri = baseUri.resolve(quizEndpoint + "/" + encodedName);
      return encodedUri.toURL();
    } catch (MalformedURLException e) {
      throw new IllegalStateException("Could not generate URL for: " + name, e);
    }
  }

  /**
   * Sends JSON data to the HTTP connection via the output stream.
   *
   * @param connection The HTTP connection to write to.
   * @param data The object to serialize to JSON.
   * @throws IOException If an I/O error occurs during writing.
   */
  private void sendData(HttpURLConnection connection, Object data) throws IOException {
    connection.setDoOutput(true);
    connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
    String json = mapper.writeValueAsString(data);
    try (OutputStream outputStream = connection.getOutputStream()) {
      byte[] input = json.getBytes(StandardCharsets.UTF_8);
      outputStream.write(input);
    }
  }

  /**
   * Reads JSON data from the HTTP connection's input stream and deserializes it.
   *
   * @param <T> The type to deserialize to.
   * @param connection The HTTP connection to read from.
   * @param type The class type for deserialization.
   * @return The deserialized object of type T.
   * @throws IOException If an I/O error occurs during reading or deserialization.
   */
  private <T> T readData(HttpURLConnection connection, Class<T> type) throws IOException {
    Reader reader = new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8);
    try (BufferedReader bufferedReader = new BufferedReader(reader)) {
      return mapper.readValue(bufferedReader, type);
    }
  }

  /**
   * Opens an HTTP connection to the specified URL with the given method.
   *
   * @param url The URL to connect to.
   * @param method The HTTP method (e.g., "GET", "PUT").
   * @return The opened HttpURLConnection.
   * @throws IOException If an I/O error occurs opening the connection.
   */
  private HttpURLConnection openConnection(URL url, String method) throws IOException {
    HttpURLConnection connection = (HttpURLConnection) url.openConnection();
    connection.setRequestMethod(method);
    connection.setConnectTimeout(CONNECTION_TIMEOUT_MILLI_SECONDS);
    connection.setReadTimeout(CONNECTION_TIMEOUT_MILLI_SECONDS);
    return connection;
  }

  /**
   * Closes the HTTP connection and checks the response status. Disconnects the connection in a
   * finally block to ensure it's always closed.
   *
   * @param connection The HTTP connection to close.
   * @return An Optional containing the HTTP status code if not successful (non-2xx), or empty if
   *     successful (200 or 204).
   * @throws IOException If an I/O error occurs getting the response code.
   */
  private Optional<Integer> closeConnection(HttpURLConnection connection) throws IOException {
    try {
      int status = connection.getResponseCode();
      if (status == HttpURLConnection.HTTP_OK || status == HttpURLConnection.HTTP_NO_CONTENT) {
        return Optional.empty();
      }
      return Optional.of(status);
    } finally {
      connection.disconnect();
    }
  }
}
