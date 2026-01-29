package com.example.farmerapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class User_buy extends AppCompatActivity {

    private RecyclerView recyclerView;
    private CropAdapter cropAdapter;
    private List<Farmer_sell.Crop> cropList;
    private FirebaseFirestore db;

    // We'll retrieve the buyer's email from Intent
    private String userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_buy);

        // Get buyer's email passed from the previous activity
        userEmail = getIntent().getStringExtra("USER_EMAIL");

        // Initialize Firestore
        db = FirebaseFirestore.getInstance();

        // Initialize views
        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Initialize crop list and adapter
        cropList = new ArrayList<>();
        cropAdapter = new CropAdapter(this, cropList);
        recyclerView.setAdapter(cropAdapter);

        // Button to navigate to cart
        findViewById(R.id.btn_view_cart).setOnClickListener(v -> {
            Intent intent = new Intent(User_buy.this, User_cart.class);
            // Forward the userEmail so the cart knows who is buying
            intent.putExtra("USER_EMAIL", userEmail);
            startActivity(intent);
        });

        // Fetch crop data from Firestore
        fetchCropData();
    }

    private void fetchCropData() {
        db.collection("Crops")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        cropList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Farmer_sell.Crop crop = document.toObject(Farmer_sell.Crop.class);

                            // Check if quantity is non-zero
                            String quantityStr = crop.getQuantity();
                            if (quantityStr != null && !quantityStr.isEmpty()) {
                                try {
                                    int quantity = Integer.parseInt(quantityStr.trim());
                                    // Only add if quantity > 0
                                    if (quantity > 0) {
                                        cropList.add(crop);
                                    }
                                } catch (NumberFormatException e) {
                                    // If parse fails, skip it or handle differently
                                }
                            }
                        }
                        cropAdapter.notifyDataSetChanged();
                    } else {
                        Toast.makeText(this, "Failed to fetch crop data: " + task.getException(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
