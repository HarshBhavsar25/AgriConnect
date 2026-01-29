package com.example.farmerapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.widget.Toolbar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class User_cart extends AppCompatActivity {

    private RecyclerView recyclerView;
    private CartAdapter cartAdapter;

    // For capturing buyer's email (passed via intent)
    private String userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_cart);

        // 1. Setup Toolbar as ActionBar (optional)
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // 2. Retrieve the userEmail from the Intent
        userEmail = getIntent().getStringExtra("USER_EMAIL");

        // 3. Retrieve cart items from the Singleton
        List<CartItem> cartItems = CartManager.getInstance().getItems();

        // Initialize RecyclerView
        recyclerView = findViewById(R.id.recyclerViewCart);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Button to place order
        Button btnPlaceOrder = findViewById(R.id.btn_place_order);
        btnPlaceOrder.setOnClickListener(v -> placeOrder());

        // Set up adapter
        cartAdapter = new CartAdapter(this, cartItems);
        recyclerView.setAdapter(cartAdapter);

        // Update the toolbar title
        updateCartSummary();
    }

    /**
     * Place an order by writing each item to the "Orders" collection,
     * then optionally reduce crop stock in "Crops".
     */
    private void placeOrder() {
        List<CartItem> cartItems = CartManager.getInstance().getItems();
        if (cartItems.isEmpty()) {
            Toast.makeText(this, "Cart is empty!", Toast.LENGTH_SHORT).show();
            return;
        }

        // We'll use Firestore to store orders
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // For each item in the cart, build an Order object/map and upload
        for (CartItem item : cartItems) {
            String farmerEmail = item.getFarmerEmail();
            String cropType = item.getCropType();
            String rate = item.getRate();
            String quantity = item.getQuantity();
            String cropImage = item.getCropImage();
            String buyerEmail = userEmail; // from the intent

            // Create an order map (or use an Order model)
            Map<String, Object> orderData = new HashMap<>();
            orderData.put("cropType", cropType);
            orderData.put("rate", rate);
            orderData.put("quantityOrdered", quantity);
            orderData.put("cropImage", cropImage);
            orderData.put("farmerEmail", farmerEmail);
            orderData.put("buyerEmail", buyerEmail);
            orderData.put("timestamp", System.currentTimeMillis());

            // Store in the "Orders" collection
            db.collection("Orders")
                    .add(orderData)
                    .addOnSuccessListener(docRef -> {
                        // Optionally reduce crop quantity in "Crops"
                        reduceCropQuantity(db, item);
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(
                                User_cart.this,
                                "Failed to place order for " + cropType + ": " + e.getMessage(),
                                Toast.LENGTH_SHORT
                        ).show();
                    });
        }

        // Clear the cart after placing orders
        CartManager.getInstance().clearCart();
        cartAdapter.notifyDataSetChanged();
        Toast.makeText(this, "Order placed successfully!", Toast.LENGTH_SHORT).show();

        updateCartSummary();
    }

    /**
     * Reduce the stock of the matching crop in Firestore,
     * identified by (cropType + farmerEmail).
     */
    private void reduceCropQuantity(FirebaseFirestore db, CartItem item) {
        db.collection("Crops")
                .whereEqualTo("cropType", item.getCropType())
                .whereEqualTo("farmerEmail", item.getFarmerEmail())
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    if (!querySnapshot.isEmpty()) {
                        // Usually only one doc if uniqueness is guaranteed
                        DocumentSnapshot doc = querySnapshot.getDocuments().get(0);

                        String currentQtyStr = doc.getString("quantity");
                        if (currentQtyStr != null) {
                            int currentQty = Integer.parseInt(currentQtyStr);
                            int purchasedQty = Integer.parseInt(item.getQuantity());
                            int newQty = currentQty - purchasedQty;

                            // Update doc
                            doc.getReference().update("quantity", String.valueOf(newQty))
                                    .addOnSuccessListener(aVoid -> {
                                        // Stock updated
                                    })
                                    .addOnFailureListener(e -> {
                                        Toast.makeText(User_cart.this,
                                                "Failed to reduce crop stock: " + e.getMessage(),
                                                Toast.LENGTH_SHORT).show();
                                    });
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(User_cart.this,
                            "Failed to find crop doc: " + e.getMessage(),
                            Toast.LENGTH_SHORT).show();
                });
    }

    /**
     * Updates the ActionBar title with total quantity & price.
     */
    private void updateCartSummary() {
        int totalQuantity = CartManager.getInstance().getTotalQuantity();
        double totalPrice = CartManager.getInstance().getTotalPrice();

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Cart (" + totalQuantity + " items) ₹" + totalPrice);
        }
    }
}
