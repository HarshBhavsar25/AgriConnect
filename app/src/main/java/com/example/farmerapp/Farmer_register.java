package com.example.farmerapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import cn.pedant.SweetAlert.SweetAlertDialog;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class Farmer_register extends AppCompatActivity {

    EditText name_btn, phone_btn, email_btn, password_btn;
    Button submit_btn;
    TextView loginnow;
    FirebaseAuth mAuth;
    FirebaseFirestore db;
    ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_farmer_register);

        // Initialize UI elements
        name_btn = findViewById(R.id.name_input);
        phone_btn = findViewById(R.id.phone_input);
        email_btn = findViewById(R.id.email_input);
        password_btn = findViewById(R.id.password_input);
        progressBar = findViewById(R.id.progressbar);
        submit_btn = findViewById(R.id.submit_button);
        loginnow = findViewById(R.id.Loginnow);

        // Initialize Firebase Auth & Firestore
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // If user wants to log in instead
        loginnow.setOnClickListener(v -> {
            Intent intent = new Intent(Farmer_register.this, Farmer_login.class);
            startActivity(intent);
            finish();
        });

        // Register Farmer
        submit_btn.setOnClickListener(v -> {
            String email = email_btn.getText().toString().trim();
            String password = password_btn.getText().toString().trim();
            String phone = phone_btn.getText().toString().trim();
            String name = name_btn.getText().toString().trim();

            progressBar.setVisibility(View.VISIBLE);

            // Simple validations
            if (TextUtils.isEmpty(email)) {
                email_btn.setError("Email is required");
                Toast.makeText(Farmer_register.this, "Enter Email", Toast.LENGTH_SHORT).show();
                progressBar.setVisibility(View.GONE);
                return;
            }

            if (TextUtils.isEmpty(password)) {
                password_btn.setError("Password is required");
                Toast.makeText(Farmer_register.this, "Enter Password", Toast.LENGTH_SHORT).show();
                progressBar.setVisibility(View.GONE);
                return;
            }

            if (TextUtils.isEmpty(name)) {
                name_btn.setError("Name is required");
                Toast.makeText(Farmer_register.this, "Enter Name", Toast.LENGTH_SHORT).show();
                progressBar.setVisibility(View.GONE);
                return;
            }

            if (TextUtils.isEmpty(phone)) {
                phone_btn.setError("Phone is required");
                Toast.makeText(Farmer_register.this, "Enter Phone", Toast.LENGTH_SHORT).show();
                progressBar.setVisibility(View.GONE);
                return;
            }

            // Create user in Firebase Auth
            mAuth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                        @Override
                        public void onComplete(@NonNull Task<AuthResult> task) {
                            progressBar.setVisibility(View.GONE);
                            if (task.isSuccessful()) {
                                // Get user ID
                                String userID = mAuth.getCurrentUser().getUid();

                                // Create a farmer map to store in Firestore
                                Map<String, Object> farmer = new HashMap<>();
                                farmer.put("name", name);
                                farmer.put("phone", phone);
                                farmer.put("email", email);
                                farmer.put("userID", userID);

                                // Store data under the same doc ID as the userID
                                db.collection("farmers").document(userID)
                                        .set(farmer)
                                        .addOnSuccessListener(aVoid -> {
                                            new SweetAlertDialog(Farmer_register.this, SweetAlertDialog.SUCCESS_TYPE)
                                                    .setTitleText("Congratulations!")
                                                    .setContentText("Account Created Successfully!")
                                                    .show();
                                            Toast.makeText(Farmer_register.this, "Farmer Registered", Toast.LENGTH_SHORT).show();
                                        })
                                        .addOnFailureListener(e -> {
                                            new SweetAlertDialog(Farmer_register.this, SweetAlertDialog.ERROR_TYPE)
                                                    .setTitleText("Error")
                                                    .setContentText("Failed to store farmer details: " + e.getMessage())
                                                    .show();
                                            Toast.makeText(Farmer_register.this, "Failed to store farmer data", Toast.LENGTH_SHORT).show();
                                        });

                            } else {
                                new SweetAlertDialog(Farmer_register.this, SweetAlertDialog.ERROR_TYPE)
                                        .setTitleText("Error")
                                        .setContentText("Authentication failed.")
                                        .show();
                                Toast.makeText(Farmer_register.this, "Authentication failed.", Toast.LENGTH_SHORT).show();
                            }
                        }
                    });
        });
    }
}
