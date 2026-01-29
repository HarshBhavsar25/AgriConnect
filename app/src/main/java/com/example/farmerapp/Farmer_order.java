    package com.example.farmerapp;

    import android.os.Bundle;
    import android.widget.Toast;

    import androidx.annotation.Nullable;
    import androidx.appcompat.app.AppCompatActivity;
    import androidx.recyclerview.widget.LinearLayoutManager;
    import androidx.recyclerview.widget.RecyclerView;

    import com.google.firebase.firestore.FirebaseFirestore;
    import com.google.firebase.firestore.QueryDocumentSnapshot;

    import java.util.ArrayList;
    import java.util.List;

    public class Farmer_order extends AppCompatActivity {

        private RecyclerView recyclerView;
        private FarmerOrderAdapter ordersAdapter;
        private List<Order> orderList;
        private FirebaseFirestore db;

        // We'll retrieve the logged-in farmer’s email from the intent
        private String farmerEmail;

        @Override
        protected void onCreate(@Nullable Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            setContentView(R.layout.activity_farmer_order);

            // Get the farmer's email from the intent (passed after login)
            farmerEmail = getIntent().getStringExtra("USER_EMAIL");

            // Initialize Firestore
            db = FirebaseFirestore.getInstance();

            // Initialize RecyclerView
            recyclerView = findViewById(R.id.recyclerViewFarmerOrders);
            recyclerView.setLayoutManager(new LinearLayoutManager(this));

            // Prepare the list & adapter
            orderList = new ArrayList<>();
            ordersAdapter = new FarmerOrderAdapter(this, orderList);
            recyclerView.setAdapter(ordersAdapter);

            // Fetch only the orders for this farmer
            fetchOrdersForFarmer();
        }

        private void fetchOrdersForFarmer() {
            if (farmerEmail == null || farmerEmail.isEmpty()) {
                Toast.makeText(this, "No farmer email found!", Toast.LENGTH_SHORT).show();
                return;
            }

            // Query the 'Orders' collection where 'farmerEmail' matches the logged-in farmer
            db.collection("Orders")
                    .whereEqualTo("farmerEmail", farmerEmail)
                    .get()
                    .addOnSuccessListener(querySnapshot -> {
                        orderList.clear();
                        for (QueryDocumentSnapshot doc : querySnapshot) {
                            Order order = doc.toObject(Order.class);
                            orderList.add(order);
                        }
                        ordersAdapter.notifyDataSetChanged();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Failed to fetch orders: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        }
    }
