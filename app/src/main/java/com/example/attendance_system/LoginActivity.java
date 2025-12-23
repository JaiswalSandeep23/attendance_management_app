package com.example.attendance_system;

//import static com.google.android.material.button.MaterialButtonToggleGroup.CornerData.start;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

//import com.google.android.gms.auth.api.signin.GoogleSignIn;
//import com.google.android.gms.auth.api.signin.GoogleSignInClient;
//import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
//import com.google.android.gms.common.SignInButton;

public class LoginActivity extends AppCompatActivity {

//    google signin
//    private GoogleSignInClient mGoogleSignInClient;
//    GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
//            .requestEmail()
//            .build();
    private EditText edtUsername, edtPassword;
    private Button btnLogin;
//    private TextView text;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

//        google signin option
//        mGoogleSignInClient = GoogleSignIn.getClient(this, gso);
//
//        SignInButton signInButton = findViewById(R.id.sign_in_button);
//        signInButton.setSize(SignInButton.SIZE_WIDE);
//        signInButton.setOnClickListener(v -> {
//            Intent signInIntent = mGoogleSignInClient.getSignInIntent();
//            startActivityForResult(signInIntent,100);
//        });

//        yahan tak

        edtUsername = findViewById(R.id.edtUsername);
        edtPassword = findViewById(R.id.edtPassword);
        btnLogin = findViewById(R.id.btnLogin);
//        text = findViewById(R.id.text);

        final DbHelper dbHelper = new DbHelper(this);


        // Handle login button click
        btnLogin.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                btnLogin.animate().scaleX(1.1f).scaleY(1.1f).setDuration(100)
                        .withEndAction(() -> btnLogin.animate().scaleX(1f).scaleY(1f).setDuration(300).start())
                        .start();

                String username = edtUsername.getText().toString();
                String password = edtPassword.getText().toString();


                if (username.isEmpty() || password.isEmpty()) {
                    Toast.makeText(LoginActivity.this, "Please fill both the fields", Toast.LENGTH_SHORT).show();
                } else {

                    // Check if user exists
                    if (dbHelper.checkUserExists(username, password)) {
                        long userId = dbHelper.getUserId(username,password); // Ye method likhna hoga

                        // SharedPreferences me user ID save karna
                        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
                        SharedPreferences.Editor editor = prefs.edit();
                        editor.putLong("USER_ID", userId);
                        editor.apply();

                        Toast.makeText(LoginActivity.this, "Login Successful", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(LoginActivity.this, MainActivity.class));
                        finish();
                    } else {
                        Toast.makeText(LoginActivity.this, "Invalid Credentials", Toast.LENGTH_SHORT).show();
                    }
                }


//                if (username.equals("sandjaiswal@gmail.com") && password.equals("582311")) {
//                    Intent intent = new Intent(LoginActivity.this, AdminPanelActivity.class);
//                    startActivity(intent);
//                    finish();
//                }
            }
        });




        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}