package rest;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Main application class for the REST server. */
@SpringBootApplication
public class QuizBackendApplication {

  /** Entrypoint for the REST server. */
  public static void main(String[] args) {
    SpringApplication.run(QuizBackendApplication.class, args);
  }
}
