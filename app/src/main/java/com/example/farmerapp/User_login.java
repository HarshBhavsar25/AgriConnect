package com.example.farmerapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import cn.pedant.SweetAlert.SweetAlertDialog;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class User_login extends AppCompatActivity {
    EditText email_btn, password_btn;
    Button login_btn;
    FirebaseAuth mAuth;
    TextView Registernow, resetpassword1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_login);

        // Initialize UI
        email_btn = findViewById(R.id.email_login);
        password_btn = findViewById(R.id.password_input);
        login_btn = findViewById(R.id.login_button1);
        Registernow = findViewById(R.id.registernow1);
        resetpassword1 = findViewById(R.id.resetpass);

        // Initialize Firebase Auth
        mAuth = FirebaseAuth.getInstance();
        EdgeToEdge.enable(this);

        // Login logic
        login_btn.setOnClickListener(v -> {
            String email1 = email_btn.getText().toString().trim();
            String password1 = password_btn.getText().toString().trim();

            if (TextUtils.isEmpty(email1)) {
                email_btn.setError("Email is required");
                Toast.makeText(User_login.this, "Enter Email", Toast.LENGTH_SHORT).show();
                return;
            }
            if (TextUtils.isEmpty(password1)) {
                password_btn.setError("Password is required");
                Toast.makeText(User_login.this, "Enter Password", Toast.LENGTH_SHORT).show();
                return;
            }

            // Sign in user
            mAuth.signInWithEmailAndPassword(email1, password1)
                    .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                        @Override
                        public void onComplete(@NonNull Task<AuthResult> task) {
                            if (task.isSuccessful()) {
                                // Sign in success
                                Toast.makeText(User_login.this, "Success", Toast.LENGTH_SHORT).show();

                                // Get the current Firebase user
                                FirebaseUser user = mAuth.getCurrentUser();
                                if (user != null) {
                                    // Retrieve the user's email
                                    String userEmail = user.getEmail();

                                    // Pass the email to the next activity
                                    Intent intent = new Intent(User_login.this, User_dashboard.class);
                                    intent.putExtra("USER_EMAIL", userEmail);
                                    startActivity(intent);
                                    finish();
                                }
                            } else {
                                new SweetAlertDialog(User_login.this, SweetAlertDialog.ERROR_TYPE)
                                        .setTitleText("Error")
                                        .setContentText("Authentication failed.")
                                        .show();
                                Toast.makeText(User_login.this, "Authentication failed.", Toast.LENGTH_SHORT).show();
                            }
                        }
                    });
        });

        // Go to Register Screen
        Registernow.setOnClickListener(v -> {
            Intent intent = new Intent(User_login.this, User_register.class);
            startActivity(intent);
            Toast.makeText(User_login.this, "Success", Toast.LENGTH_SHORT).show();
        });

        // Reset Password
        resetpassword1.setOnClickListener(v -> {
            String email1 = email_btn.getText().toString().trim();
            if (TextUtils.isEmpty(email1)) {
                email_btn.setError("Email is required");
                Toast.makeText(User_login.this, "Enter Email", Toast.LENGTH_SHORT).show();
                return;
            }
            mAuth.sendPasswordResetEmail(email1).addOnSuccessListener((OnSuccessListener<Void>) unused ->
                    new SweetAlertDialog(User_login.this, SweetAlertDialog.SUCCESS_TYPE)
                            .setTitleText("Success")
                            .setContentText("Password Reset link sent to email")
                            .show()
            );
        });
    }
}
