package com.example.farmerapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class User_dashboard extends AppCompatActivity {

    private String userID, userEmail;
    private ImageButton btnBuy, btnAdd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_user_dashboard);

        // Handle edge-to-edge layout if desired
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Retrieve user data from Intent
        userID = getIntent().getStringExtra("USER_ID");
        userEmail = getIntent().getStringExtra("USER_EMAIL");

        // Initialize ImageButtons
        btnBuy = findViewById(R.id.btn_buy_crops);
        btnAdd = findViewById(R.id.btn_rent_equipment);

        // Navigate to User_buy
        btnBuy.setOnClickListener(v -> {
            Intent intent = new Intent(User_dashboard.this, User_buy.class);
            // Pass along the same userID and userEmail
            intent.putExtra("USER_ID", userID);
            intent.putExtra("USER_EMAIL", userEmail);
            startActivity(intent);
        });

        // Navigate to User_add
        btnAdd.setOnClickListener(v -> {
            Intent intent = new Intent(User_dashboard.this, User_rent.class);
            intent.putExtra("USER_ID", userID);
            intent.putExtra("USER_EMAIL", userEmail);
            startActivity(intent);
        });
    }
}
