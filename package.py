import os
import subprocess

os.chdir("quiz-app")
# check=True means it will exit if verify fails
subprocess.run("mvn clean package -DskipPackage=false -T 1C", shell=True)
