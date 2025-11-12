import os
import subprocess
import argparse

parser = argparse.ArgumentParser()
parser.add_argument("--skip-checkstyle", action="store_true", help="Skip checking checkstyle")
args, _ = parser.parse_known_args()

os.chdir("quiz-app") # cd to correct dir

# Run spotless silently
subprocess.run("mvn spotless:apply", shell=True, stdout=subprocess.DEVNULL)

if not args.skip_checkstyle:
  # Get remaining warnings from checkstyle
  result = subprocess.run(
      "mvn checkstyle:check",
      capture_output=True,
      text=True,
      shell=True
  )
  warnings = []
  for line in result.stdout.splitlines():
      if line.startswith("[WARN]"):
          warnings.append(line)
  if not warnings:
    print("No remaining checkstyle errors!")
  else:
    print("Remaining checkstyle warnings:")
    for warning in warnings:
      print(warning)
