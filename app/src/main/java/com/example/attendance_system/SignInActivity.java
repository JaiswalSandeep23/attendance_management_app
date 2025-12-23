package com.example.attendance_system;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class SignInActivity extends AppCompatActivity {
    private EditText edtUsername, edtPassword;
    private Button btnSignUp;
    private TextView text;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        // Check if user is already registered
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        boolean isRegistered = prefs.getBoolean("IS_REGISTERED", true);

//        if (isRegistered) {
//            // User already registered, skip this activity
//            startActivity(new Intent(SignInActivity.this, LoginActivity.class));
//            finish();
//            return;
//        }

        setContentView(R.layout.activity_sign_in);


        edtUsername = findViewById(R.id.edtUsername);
        edtPassword = findViewById(R.id.edtPassword);
        btnSignUp = findViewById(R.id.btnLogin);
        text = findViewById(R.id.text);

        final DbHelper dbHelper = new DbHelper(this);



        btnSignUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                btnSignUp.animate().scaleX(1.1f).scaleY(1.1f).setDuration(100)
                        .withEndAction(() -> btnSignUp.animate().scaleX(1f).scaleY(1f).setDuration(300).start())
                        .start();

//                String username = edtUsername.getText().toString().trim();
                String email = edtUsername.getText().toString().trim();
                String password = edtPassword.getText().toString().trim();

                if (email.isEmpty() || password.isEmpty()) {
                    Toast.makeText(SignInActivity.this, "Please fill both the fields", Toast.LENGTH_SHORT).show();
                }

                else if (!isValidEmail(email)) {
                    Toast.makeText(SignInActivity.this, "Invalid Email Address", Toast.LENGTH_SHORT).show();
                    return;
                }


               else if (!isValidPassword(password)) {
                    Toast.makeText(SignInActivity.this, "Password must be at least 6 characters,include 1 number & 1 special character", Toast.LENGTH_LONG).show();
                    return;
                }

                // Add user to database
                boolean isRegistered = dbHelper.addUser(email, password);

                if (isRegistered) {
                    // Save registration status
                    SharedPreferences.Editor editor = prefs.edit();
                    editor.putBoolean("IS_REGISTERED", true);
                    editor.apply();

                    Toast.makeText(SignInActivity.this, "Registration Successful", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(SignInActivity.this, LoginActivity.class);
                    startActivity(intent);
                } else {
                    Toast.makeText(SignInActivity.this, "Registration failed. Try again.", Toast.LENGTH_SHORT).show();
                }
            }
        });



        text.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(SignInActivity.this, LoginActivity.class);
                startActivity(intent);

            }
        });


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private boolean isValidPassword(String password) {
        return password.length() >= 6 && password.matches("^(?=.*[0-9])(?=.*[@#$%^&+=]).{6,}$");
    }

    private boolean isValidEmail(String email) {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches();

    }
}