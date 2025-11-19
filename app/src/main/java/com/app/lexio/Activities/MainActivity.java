package com.app.lexio.Activities;

import androidx.appcompat.app.AppCompatActivity;
import android.app.ProgressDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.app.lexio.R;
import com.app.lexio.network.ApiClient;
import com.app.lexio.network.ApiInterface;
import com.app.lexio.models.LoginResponse;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    EditText emailInput, passwordInput;
    Button loginBtn;
    TextView signup;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // ⭐ INITIALIZE ApiClient - CRITICAL!
        ApiClient.init(this);

        emailInput = findViewById(R.id.emailInput);
        passwordInput = findViewById(R.id.passwordInput);
        loginBtn = findViewById(R.id.loginBtn);
        signup = findViewById(R.id.signup);

        loginBtn.setOnClickListener(v -> loginUser());

        signup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, Register.class);
                startActivity(intent);
            }
        });
    }

    private void loginUser() {
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        ProgressDialog progress = new ProgressDialog(this);
        progress.setMessage("Logging in...");
        progress.setCancelable(false);
        progress.show();

        ApiInterface api = ApiClient.getClient().create(ApiInterface.class);
        Call<LoginResponse> call = api.loginUser(email, password);

        call.enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                progress.dismiss();
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    String userName = response.body().getUser().getUserName();
                    int userId = response.body().getUser().getUserId();
                    String role = response.body().getUser().getRole();

                    // Generate auth token
                    String authToken = "session_" + userId + "_" + System.currentTimeMillis();

                    // DEBUG: Log what we're about to save
                    android.util.Log.d("MainActivity", "=== SAVING SESSION ===");
                    android.util.Log.d("MainActivity", "UserName: " + userName);
                    android.util.Log.d("MainActivity", "UserId: " + userId);
                    android.util.Log.d("MainActivity", "Role: " + role);
                    android.util.Log.d("MainActivity", "AuthToken: " + authToken);

                    // Save login session
                    SharedPreferences prefs = getSharedPreferences("LexioPrefs", MODE_PRIVATE);
                    boolean saved = prefs.edit()
                            .putString("UserName", userName)
                            .putInt("UserId", userId)
                            .putString("UserRole", role)
                            .putString("auth_token", authToken)
                            .commit(); // Use commit() instead of apply() to ensure it's saved immediately

                    android.util.Log.d("MainActivity", "Save successful: " + saved);

                    // DEBUG: Verify it was saved
                    int verifyUserId = prefs.getInt("UserId", -1);
                    String verifyToken = prefs.getString("auth_token", null);
                    android.util.Log.d("MainActivity", "=== VERIFIED DATA ===");
                    android.util.Log.d("MainActivity", "Read UserId: " + verifyUserId);
                    android.util.Log.d("MainActivity", "Read AuthToken: " + verifyToken);

                    Toast.makeText(MainActivity.this, "Welcome " + userName, Toast.LENGTH_SHORT).show();

                    // Redirect based on role
                    Intent intent;
                    if ("student".equalsIgnoreCase(role)) {
                        intent = new Intent(MainActivity.this, Child.class);
                    } else if ("parent".equalsIgnoreCase(role)) {
                        intent = new Intent(MainActivity.this, Parent.class);
                    } else {
                        intent = new Intent(MainActivity.this, Child.class);
                    }

                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(MainActivity.this, "Invalid credentials", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                progress.dismiss();
                Toast.makeText(MainActivity.this, "Connection failed: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}