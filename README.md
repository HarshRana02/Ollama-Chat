Ollama-Chat is a small client-server mobile chat application that provides an Android interface for chatting with a locally hosted Ollama large language model. It also includes Flask APIs for user signup and login backed by PostgreSQL, allowing users to authenticate before accessing the chat screen.

### Stack

- **Language(s):** Java for Android, Python for the backend
- **Framework / runtime:** Native Android application with Gradle; Flask APIs running on Python
- **Notable libraries:** OkHttp, Ollama Python client, Flask-SQLAlchemy, PostgreSQL via `psycopg2-binary`, Werkzeug password hashing
- **Model:** Ollama `gemma:2b`

## How it's organized

```text
android_client/
  app/
    src/main/java/com/example/ollamachat/
      LoginActivity.java     Login form and login API request
      SignupActivity.java    Account creation form and signup API request
      MainActivity.java      Chat UI and Ollama request handling
    src/main/res/
      layout/                Login, signup, and chat XML layouts
      values/                Application strings
    build.gradle             Android SDK, Java 17, and dependency configuration
  build.gradle               Android Gradle Plugin configuration
  gradle.properties          API URLs and Gradle/JDK settings
  settings.gradle             Android project setup

python_server/
  api/
    login.py                 Flask login API on port 5001
    signup.py                Flask signup API on port 5000
    ollama_chat.py           Flask chat API on port 5002
    all_api.py               Development helper that starts all three APIs
  requirements.txt            Python backend dependencies

project_details.txt           Architecture and component interaction notes
README.md                     Android APK build command
```

**How it fits together:** The Android app starts with `LoginActivity`, which sends email and password JSON payloads to the Flask `/login` endpoint. New users can register through `SignupActivity` and the `/signup` endpoint; passwords are stored as Werkzeug hashes in PostgreSQL. After login, `MainActivity` sends chat messages through OkHttp to `/chat`, where `ollama_chat.py` forwards them to the local `gemma:2b` model and returns the generated reply to the Android UI.

The backend is split into three independent Flask processes: signup on port `5000`, login on port `5001`, and chat on port `5002`. `all_api.py` starts these processes together for development.

## How to run it

### Start the Python backend

Install the dependencies:

```bash
cd python_server
python3 -m pip install -r requirements.txt
```

The login and signup services require PostgreSQL connection variables:

```bash
export DB_USER=your_user
export DB_PASSWORD=your_password
export DB_HOST=your_host
export DB_PORT=5432
export DB_NAME=your_database
```

Make sure Ollama is installed and the model is available:

```bash
ollama pull gemma:2b
```

Start all three development APIs:

```bash
cd api
python3 all_api.py
```

Alternatively, run an individual service:

```bash
cd python_server/api
python3 login.py          # port 5001
python3 signup.py         # port 5000
python3 ollama_chat.py    # port 5002
```

### Configure and build the Android app

Update the API addresses in `android_client/gradle.properties` so they point to the machine running the Flask services:

```properties
CHAT_API=http://your-server:5002/chat
LOGIN_API=http://your-server:5001/login
SIGNUP_API=http://your-server:5000/signup
```

Then build the debug APK:

```bash
cd android_client
./gradlew assembleDebug
```

The Android app expects cleartext HTTP connections and uses Java 17, with `BuildConfig` values supplying the backend URLs at build time.
