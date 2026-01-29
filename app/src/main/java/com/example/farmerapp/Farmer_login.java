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
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import cn.pedant.SweetAlert.SweetAlertDialog;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class Farmer_login extends AppCompatActivity {
    EditText email_btn, password_btn;
    Button login_btn;
    FirebaseAuth mAuth;
    TextView Registernow, resetpassword1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_farmer_login);

        // Initialize views
        email_btn = findViewById(R.id.email_login);
        password_btn = findViewById(R.id.password_input);
        login_btn = findViewById(R.id.login_button1);
        Registernow = findViewById(R.id.registernow1);
        resetpassword1 = findViewById(R.id.resetpass);

        mAuth = FirebaseAuth.getInstance();
        EdgeToEdge.enable(this);

        // Handle edge-to-edge insets for fancy layout (if used)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.Student_login), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Login logic
        login_btn.setOnClickListener(v -> {
            String email1 = email_btn.getText().toString().trim();
            String password1 = password_btn.getText().toString().trim();

            if (TextUtils.isEmpty(email1)) {
                email_btn.setError("Email is required");
                Toast.makeText(Farmer_login.this, "Enter Email", Toast.LENGTH_SHORT).show();
                return;
            }
            if (TextUtils.isEmpty(password1)) {
                password_btn.setError("Password is required");
                Toast.makeText(Farmer_login.this, "Enter Password", Toast.LENGTH_SHORT).show();
                return;
            }

            // Sign in existing user
            mAuth.signInWithEmailAndPassword(email1, password1)
                    .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                        @Override
                        public void onComplete(@NonNull Task<AuthResult> task) {
                            if (task.isSuccessful()) {
                                // Sign in success
                                Toast.makeText(Farmer_login.this, "Success", Toast.LENGTH_SHORT).show();

                                FirebaseUser user = mAuth.getCurrentUser();
                                if (user != null) {
                                    String userID = user.getUid();
                                    String userEmail = user.getEmail();

                                    // Send userID & userEmail to next activity
                                    Intent intent = new Intent(Farmer_login.this, Farmer_dashboard.class);
                                    intent.putExtra("USER_ID", userID);
                                    intent.putExtra("USER_EMAIL", userEmail);
                                    startActivity(intent);
                                    finish();
                                }
                            } else {
                                // Sign in fails
                                new SweetAlertDialog(Farmer_login.this, SweetAlertDialog.ERROR_TYPE)
                                        .setTitleText("Error")
                                        .setContentText("Authentication failed.")
                                        .show();
                                Toast.makeText(Farmer_login.this, "Authentication failed.", Toast.LENGTH_SHORT).show();
                            }
                        }
                    });
        });

        // Go to register screen
        Registernow.setOnClickListener(v -> {
            Intent intent = new Intent(Farmer_login.this, Farmer_register.class);
            startActivity(intent);
            Toast.makeText(Farmer_login.this, "Success", Toast.LENGTH_SHORT).show();
        });

        // Reset password
        resetpassword1.setOnClickListener(v -> {
            String email1 = email_btn.getText().toString().trim();
            if (TextUtils.isEmpty(email1)) {
                email_btn.setError("Email is required");
                Toast.makeText(Farmer_login.this, "Enter Email", Toast.LENGTH_SHORT).show();
                return;
            }
            mAuth.sendPasswordResetEmail(email1).addOnSuccessListener(new OnSuccessListener<Void>() {
                @Override
                public void onSuccess(Void unused) {
                    new SweetAlertDialog(Farmer_login.this, SweetAlertDialog.SUCCESS_TYPE)
                            .setTitleText("Success")
                            .setContentText("Password Reset link sent to email")
                            .show();
                }
            });
        });
    }
}
