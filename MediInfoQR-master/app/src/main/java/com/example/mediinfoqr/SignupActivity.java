package com.example.mediinfoqr;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class SignupActivity extends AppCompatActivity {

    EditText signupEmail, signupPassword;
    Button createAccountBtn;
    FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        // Views
        signupEmail = findViewById(R.id.signupEmail);
        signupPassword = findViewById(R.id.signupPassword);
        createAccountBtn = findViewById(R.id.createAccountBtn);

        // Firebase Auth
        auth = FirebaseAuth.getInstance();

        createAccountBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String email = signupEmail.getText().toString().trim();
                String password = signupPassword.getText().toString().trim();

                if (email.isEmpty() || password.isEmpty()) {
                    Toast.makeText(SignupActivity.this,
                            "Please fill all fields",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                if (password.length() < 6) {
                    Toast.makeText(SignupActivity.this,
                            "Password must be at least 6 characters",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                // 🔥 Firebase Create Account
                auth.createUserWithEmailAndPassword(email, password)
                        .addOnSuccessListener(authResult -> {

                            Toast.makeText(SignupActivity.this,
                                    "Account created successfully",
                                    Toast.LENGTH_SHORT).show();

                            // Go to Login / Main screen
                            startActivity(new Intent(SignupActivity.this, MainActivity.class));
                            finish();

                        })
                        .addOnFailureListener(e ->
                                Toast.makeText(SignupActivity.this,
                                        e.getMessage(),
                                        Toast.LENGTH_LONG).show()
                        );
            }
        });
    }
}
