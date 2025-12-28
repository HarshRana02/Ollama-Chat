// Main logic for the Ollama Chat Android application.
// This file handles UI interactions, sending messages to a local Ollama server, and displaying responses.

package com.example.ollamachat;

import android.os.Bundle; // Android lifecycle management 
import android.widget.*; // UI components like TextView, EditText, Button
import androidx.appcompat.app.AppCompatActivity; // Base class for activities that use the support library's design components 
import okhttp3.*; // OkHttp library for HTTP requests in Java and Android
import android.text.method.ScrollingMovementMethod; // Allow TextView to scroll
import org.json.JSONObject; // A class for handling JSON objects (ollama reply)
import java.io.IOException; // Exception handling for IO operations
import java.util.concurrent.TimeUnit; // Time units for timeout configuration

/* 
This is the main entry point for the app's activity. It handles the UI and communication with the Ollama server.

client: An instance of OkHttpClient used for making HTTP requests to the Ollama server.
chatResponse: A TextView to display the chat messages and responses.
userInput: An EditText for the user to type their messages.
*/
public class MainActivity extends AppCompatActivity {
    // Increased timeout to accommodate slower local LLM generation times
    private final OkHttpClient client = new OkHttpClient.Builder()
            .readTimeout(60, TimeUnit.SECONDS)
            .connectTimeout(30, TimeUnit.SECONDS)
            .build();
    private Call currentCall; // Keep track of the current network call
    private TextView chatResponse;
    private EditText userInput;
    
    // Replace with your laptop's local IP address
    /* 
    This is the IP address of the machine running the server.
    */

    private static final String SERVER_URL = BuildConfig.CHAT_API;

    /* 
    This method performs the initial setup when the activity is created, linking code to UI elements and setting up event listeners.

    onCreate: Called when the activity is first created. This is where you initialize the UI and set up event listeners.
    */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        /* 
        Initialize UI elements by finding them by their IDs from the activity_main.xml file.
         * chatResponse: TextView to display chat messages.
         * userInput: EditText for user input. 
         * sendBtn: Button to send the user's message.
        */
        chatResponse = findViewById(R.id.chatResponse);
        chatResponse.setMovementMethod(new ScrollingMovementMethod()); // Enable manual scrolling for long chats
        userInput = findViewById(R.id.userInput);
        Button sendBtn = findViewById(R.id.sendBtn);

        /*
        What happens when the send button is clicked, The code runs every time the user clicks Send button:
         * Retrieve the message from userInput.
         * If the message is not empty, append it to chatResponse TextView.
         * Clear the userInput field.
         * Call sendMessageToServer to send the message to the Ollama server.
        */
        sendBtn.setOnClickListener(v -> {
            String message = userInput.getText().toString();
            if (!message.isEmpty()) {
                chatResponse.append("\nYou: " + message);
                userInput.setText("");
                sendMessageToServer(message);
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Cancel any pending network requests to prevent memory leaks or crashes
        if (currentCall != null) {
            currentCall.cancel();
        }
    }

    /*
    This method encapsulates the logic for sending a message to the server and takes user's message strinf as parameter.

    It creats a JSON object, key = "message" and value = user's message.
    */
    private void sendMessageToServer(String message) {
        JSONObject json = new JSONObject();
        try {
            json.put("message", message);
        } catch (Exception e) {
            e.printStackTrace();
        }

        /*
        Creates a RequestBody from the JSON object which OkHttp uses to represent body of POST request.

        json.toString: Converts the JSON object to a string.
        MediaType.get("application/json; charset=utf-8"):
        Specifies the media type of the request body as JSON with UTF-8 encoding. 

        This is crucial for the server to correctly interpret the incoming data.
        */
        RequestBody body = RequestBody.create(
                json.toString(), MediaType.get("application/json; charset=utf-8"));

        /*
        This uses OkHttp builder pattern to construct the final HTTP request.
            * url(SERVER_URL): Sets the URL to which the request is sent.
            * post(body): Specifies that this is a POST request and attaches the request body created earlier.
            * build(): Finalizes the construction of the Request object.
        */
        Request request = new Request.Builder()
                .url(SERVER_URL)
                .post(body)
                .build();

        /* 
        Performing the HTTP request asynchronously, so that the UI thread is not hanged. 
        This prevents the app from freezing while waiting for the server's response.

        client.newCall(request): Prepares the request for execution.

        enqueue(new Callback()): Executes the request asynchronously in the background and provides a Callback to handle the response or failure.
        */
        currentCall = client.newCall(request);
        currentCall.enqueue(new Callback() { 

            /*
            This Callback method is executed if the request fails, e.g., due to network issues, server is down, incorrect IP address.

            runOnUiThread(...): UI element can olny be updated from main UI thread. Since this thread is running in the background, runOnUiThread is used to show the error message on the UI.
            */
            @Override
            public void onFailure(Call call, IOException e) {
                // Check if the call was canceled (e.g., app closed) to avoid UI updates
                if (!call.isCanceled()) {
                    runOnUiThread(() -> chatResponse.append("\nError: " + e.getMessage()));
                }
            }

            /*
            This Callback method is executed if the request is successful, but the server might return an error status code.

            Checks if response is successful (HTTP status code 200-299 OK). Try block then parse the response.

                * response.body().string(): Extracts the response body as a string.
                * new JSONObject(responseData): Converts the response string into a JSON object.
                * resJson.getString("reply"): Extracts the "reply" field from the JSON object.
                * runOnUiThread: Updates the UI with the received reply on the main thread.
            */
            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful() && response.body() != null) {
                    try {
                        String responseData = response.body().string();
                        JSONObject resJson = new JSONObject(responseData);
                        String reply = resJson.getString("reply");
                        
                        runOnUiThread(() -> chatResponse.append("\nGemma: " + reply + "\n"));
                        
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } else {
                    runOnUiThread(() -> chatResponse.append("\nError: Server returned " + response.code()));
                }
            }
        });
    }
}