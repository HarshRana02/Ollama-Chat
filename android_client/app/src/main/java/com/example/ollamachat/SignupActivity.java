package com.example.ollamachat;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import okhttp3.*;
import org.json.JSONObject;
import java.io.IOException;

public class SignupActivity extends AppCompatActivity {
    // Ensure this matches your server IP and the port defined in signup.py (5000)
    private static final String SIGNUP_URL = BuildConfig.SIGNUP_API;
    private final OkHttpClient client = new OkHttpClient();
    private Call currentCall;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        EditText usernameInput = findViewById(R.id.signupUsername);
        EditText emailInput = findViewById(R.id.signupEmail);
        EditText passwordInput = findViewById(R.id.signupPassword);
        Button signupBtn = findViewById(R.id.signupBtn);

        signupBtn.setOnClickListener(v -> {
            String username = usernameInput.getText().toString();
            String email = emailInput.getText().toString();
            String password = passwordInput.getText().toString();

            if (!username.isEmpty() && !email.isEmpty() && !password.isEmpty()) {
                performSignup(username, email, password);
            } else {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (currentCall != null) {
            currentCall.cancel();
        }
    }

    private void performSignup(String username, String email, String password) {
        JSONObject json = new JSONObject();
        try {
            json.put("username", username);
            json.put("email", email);
            json.put("password", password);
        } catch (Exception e) {
            e.printStackTrace();
        }

        RequestBody body = RequestBody.create(
                json.toString(), MediaType.get("application/json; charset=utf-8"));

        Request request = new Request.Builder()
                .url(SIGNUP_URL)
                .post(body)
                .build();

        currentCall = client.newCall(request);
        currentCall.enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                if (!call.isCanceled()) {
                    runOnUiThread(() -> Toast.makeText(SignupActivity.this, "Signup Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                }
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                try (ResponseBody responseBody = response.body()) {
                    if (responseBody != null) {
                        String responseData = responseBody.string();
                        JSONObject json = new JSONObject(responseData);

                        if (response.isSuccessful()) {
                            String message = json.optString("message", "Signup Successful");
                            runOnUiThread(() -> {
                                Toast.makeText(SignupActivity.this, message, Toast.LENGTH_SHORT).show();
                                finish(); // Go back to Login
                            });
                        } else {
                            String error = json.optString("Error", "Signup Failed");
                            runOnUiThread(() -> Toast.makeText(SignupActivity.this, error, Toast.LENGTH_SHORT).show());
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    runOnUiThread(() -> Toast.makeText(SignupActivity.this, "An error occurred", Toast.LENGTH_SHORT).show());
                }
            }
        });
    }
}