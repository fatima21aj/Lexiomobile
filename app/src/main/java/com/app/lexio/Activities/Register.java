package com.app.lexio.Activities;

import androidx.appcompat.app.AppCompatActivity;
import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import com.app.lexio.R;
import com.app.lexio.models.GenericResponse;
import com.app.lexio.network.ApiClient;
import com.app.lexio.network.ApiInterface;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Register extends AppCompatActivity {

    TextInputEditText fullNameInput, userNameInput, emailInput, passwordInput;
    RadioButton radioStudent, radioParent;
    MaterialCardView studentCard, parentCard;
    Button registerBtn;
    TextView loginLink;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Initialize TextInputEditText fields
        fullNameInput = findViewById(R.id.fullNameInput);
        userNameInput = findViewById(R.id.userNameInput);
        emailInput = findViewById(R.id.emailInput);
        passwordInput = findViewById(R.id.passwordInput);

        // Initialize radio buttons and cards
        radioStudent = findViewById(R.id.radioStudent);
        radioParent = findViewById(R.id.radioParent);
        studentCard = findViewById(R.id.studentCard);
        parentCard = findViewById(R.id.parentCard);

        registerBtn = findViewById(R.id.registerBtn);
        loginLink = findViewById(R.id.loginLink);

        // Handle card clicks for role selection
        studentCard.setOnClickListener(v -> {
            radioStudent.setChecked(true);
            radioParent.setChecked(false);
            studentCard.setStrokeColor(getResources().getColor(android.R.color.holo_blue_light));
            parentCard.setStrokeColor(getResources().getColor(R.color.border_gray));
        });

        parentCard.setOnClickListener(v -> {
            radioParent.setChecked(true);
            radioStudent.setChecked(false);
            parentCard.setStrokeColor(getResources().getColor(android.R.color.holo_blue_light));
            studentCard.setStrokeColor(getResources().getColor(R.color.border_gray));
        });

        registerBtn.setOnClickListener(v -> registerUser());
        loginLink.setOnClickListener(v ->
                startActivity(new Intent(Register.this, MainActivity.class)));
    }

    private void registerUser() {
        String fullName = fullNameInput.getText().toString().trim();
        String userName = userNameInput.getText().toString().trim();
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();

        if (fullName.isEmpty() || userName.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!radioStudent.isChecked() && !radioParent.isChecked()) {
            Toast.makeText(this, "Please select a role", Toast.LENGTH_SHORT).show();
            return;
        }

        String role = radioStudent.isChecked() ? "student" : "parent";

        ProgressDialog progress = new ProgressDialog(this);
        progress.setMessage("Creating account...");
        progress.setCancelable(false);
        progress.show();

        ApiInterface api = ApiClient.getClient().create(ApiInterface.class);
        Call<GenericResponse> call = api.registerUser(fullName, userName, email, password, role);

        call.enqueue(new Callback<GenericResponse>() {
            @Override
            public void onResponse(Call<GenericResponse> call, Response<GenericResponse> response) {
                progress.dismiss();
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    Toast.makeText(Register.this, "Registration successful!", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(Register.this, MainActivity.class));
                    finish();
                } else {
                    Toast.makeText(Register.this, "Failed: " + (response.body() != null ? response.body().getMessage() : "Unknown error"), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<GenericResponse> call, Throwable t) {
                progress.dismiss();
                Toast.makeText(Register.this, "Connection failed: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}