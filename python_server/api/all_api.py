# for development purpose only

import subprocess

subprocess.Popen(["python3", "login.py"])
subprocess.Popen(["python3", "signup.py"])
subprocess.Popen(["python3", "ollama_chat.py"])

input("Press Enter to stop all servers...")