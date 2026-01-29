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

public class User_rent extends AppCompatActivity {

    private RecyclerView recyclerView;
    private EquipmentAdapter equipmentAdapter;    // We'll create this adapter
    private List<Farmer_rent.Equipment> equipmentList;
    private FirebaseFirestore db;

    // We'll retrieve the buyer's userEmail from Intent
    private String userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_rent);

        // Get the user/buyer’s email if needed
        userEmail = getIntent().getStringExtra("USER_EMAIL");

        // Initialize Firestore
        db = FirebaseFirestore.getInstance();

        // Initialize views
        recyclerView = findViewById(R.id.recyclerViewEquipment);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Initialize equipment list and adapter
        equipmentList = new ArrayList<>();
        // We'll build an EquipmentAdapter next
        equipmentAdapter = new EquipmentAdapter(this, equipmentList);
        recyclerView.setAdapter(equipmentAdapter);

        // If you have a cart for equipment, you can do something similar:
        // findViewById(R.id.btn_view_cart).setOnClickListener(v -> {
        //    Intent intent = new Intent(User_rent.this, User_equipment_cart.class);
        //    intent.putExtra("USER_EMAIL", userEmail);
        //    startActivity(intent);
        // });

        // Fetch equipment data from Firestore
        fetchEquipmentData();
    }

    private void fetchEquipmentData() {
        db.collection("EquipmentRent") // The same collection where farmers post equipment
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        equipmentList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Farmer_rent.Equipment equipment =
                                    document.toObject(Farmer_rent.Equipment.class);
                            equipmentList.add(equipment);
                        }
                        equipmentAdapter.notifyDataSetChanged();
                    } else {
                        Toast.makeText(this, "Failed to fetch equipment: "
                                + task.getException(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
