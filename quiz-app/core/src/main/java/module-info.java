module quiz.core {
  exports core;

  opens core to
      tools.jackson.databind;

  requires tools.jackson.databind;
  requires static com.github.spotbugs.annotations;
}
