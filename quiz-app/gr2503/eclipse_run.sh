#!/usr/bin/env bash
set -e

# navigate to correct folder
cd "$(dirname "$0")"

# if sdkman-init.sh exists run the file
if [ -f "$HOME/.sdkman/bin/sdkman-init.sh" ]; then
  # shellcheck disable=SC1091
  source "$HOME/.sdkman/bin/sdkman-init.sh"
else
  echo "Did not find sdkman-init.sh. Install SDKMAN! or update path." >&2
  exit 1
fi

# install and activate correct maven and java version
sdk env install >/dev/null

cd quiz-app

mvn clean install

# <Chat-gpt 5>
# start rest api in background and kill it when done
( cd rest && mvn spring-boot:run ) &
REST_PID=$!
trap "kill $REST_PID 2>/dev/null || true" EXIT
# </Chat-gpt 5>

cd ui
mvn javafx:run
