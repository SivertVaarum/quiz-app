import os
import subprocess
import webbrowser

# Assume sdkman has been setup

# Run Maven build
os.chdir("quiz-app")
# check=True means it will exit if verify fails
subprocess.run("mvn clean verify -T 1C", shell=True,check=True)

# Open JaCoCo report
report_path = os.path.abspath("jacoco/index.html") # Get abs path
# Gets stuck on mac if just running .open(), dont know why
webbrowser.open_new_tab(f"file://{report_path}")
