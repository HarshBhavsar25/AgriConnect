package com.example.farmerapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;

public class Farmer_dashboard extends AppCompatActivity {

    private String userID, userEmail;
    private ImageButton btnInfoFill, btnSell, order, market, rent;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_farmer_dashboard);

        // Retrieve user info from Intent (passed after login)
        userID = getIntent().getStringExtra("USER_ID");
        userEmail = getIntent().getStringExtra("USER_EMAIL");

        // Initialize buttons
        order = findViewById(R.id.order);
        btnInfoFill = findViewById(R.id.imageButtonInfoFill);
        btnSell = findViewById(R.id.imageButtonSell);
        market = findViewById(R.id.market);
        rent = findViewById(R.id.rent);

        // Info Fill
        btnInfoFill.setOnClickListener(v -> {
            Intent intent = new Intent(Farmer_dashboard.this, Farmer_infofill.class);
            intent.putExtra("USER_ID", userID);
            intent.putExtra("USER_EMAIL", userEmail);
            startActivity(intent);
        });

        // Rent Equipment (retrieve farmer phone from Firestore)
        rent.setOnClickListener(v -> {
            FirebaseFirestore db = FirebaseFirestore.getInstance();

            db.collection("farmers").document(userID)
                    .get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            // Extract phone from the doc
                            String phone = documentSnapshot.getString("phone");

                            // Pass email + phone to Farmer_rent
                            Intent intent = new Intent(Farmer_dashboard.this, Farmer_rent.class);
                            intent.putExtra("USER_EMAIL", userEmail);
                            intent.putExtra("USER_ID", userID);
                            intent.putExtra("FARMER_PHONE", phone);
                            startActivity(intent);

                        } else {
                            Toast.makeText(this, "Farmer data not found in Firestore!", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Failed to fetch farmer phone: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        });

        // Orders
        order.setOnClickListener(v -> {
            Intent intent = new Intent(Farmer_dashboard.this, Farmer_order.class);
            intent.putExtra("USER_ID", userID);
            intent.putExtra("USER_EMAIL", userEmail);
            startActivity(intent);
        });

        // Sell Crops
        btnSell.setOnClickListener(v -> {
            Intent intent = new Intent(Farmer_dashboard.this, Farmer_sell.class);
            intent.putExtra("USER_ID", userID);
            intent.putExtra("USER_EMAIL", userEmail);
            startActivity(intent);
        });

        // Market Insights
        market.setOnClickListener(v -> {
            Intent intent = new Intent(Farmer_dashboard.this, Market_insight.class);
            intent.putExtra("USER_ID", userID);
            intent.putExtra("USER_EMAIL", userEmail);
            startActivity(intent);
        });
    }
}
