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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * This activity shows the average rate for each crop type
 * that farmers have posted in the "Crops" collection.
 */
public class Market_insight extends AppCompatActivity {

    private RecyclerView recyclerView;
    private MarketInsightAdapter adapter;
    private List<CropInsight> insightList; // for storing the average results

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_market_insight);

        recyclerView = findViewById(R.id.recyclerViewMarketInsight);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        insightList = new ArrayList<>();
        adapter = new MarketInsightAdapter(this, insightList);
        recyclerView.setAdapter(adapter);

        fetchAndComputeAverages();
    }

    private void fetchAndComputeAverages() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        db.collection("Crops")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    // Map of cropType -> (sum of rates, count of docs)
                    Map<String, Pair> aggregator = new HashMap<>();

                    for (QueryDocumentSnapshot doc : querySnapshot) {
                        String cropType = doc.getString("cropType");
                        String rateStr = doc.getString("rate");

                        if (cropType != null && rateStr != null) {
                            try {
                                double rate = Double.parseDouble(rateStr);

                                // If we haven't seen this cropType before, initialize
                                if (!aggregator.containsKey(cropType)) {
                                    aggregator.put(cropType, new Pair(rate, 1));
                                } else {
                                    // update sum + count
                                    Pair existing = aggregator.get(cropType);
                                    double newSum = existing.sum + rate;
                                    int newCount = existing.count + 1;
                                    aggregator.put(cropType, new Pair(newSum, newCount));
                                }
                            } catch (NumberFormatException e) {
                                // skip invalid rate
                            }
                        }
                    }

                    // Now compute average for each cropType
                    insightList.clear();
                    for (Map.Entry<String, Pair> entry : aggregator.entrySet()) {
                        String cropType = entry.getKey();
                        Pair pair = entry.getValue();
                        double avg = pair.sum / pair.count;

                        insightList.add(new CropInsight(cropType, avg));
                    }

                    // Notify adapter
                    adapter.notifyDataSetChanged();

                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to fetch crops: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    // Simple helper class to track sum + count
    private static class Pair {
        double sum;
        int count;

        public Pair(double sum, int count) {
            this.sum = sum;
            this.count = count;
        }
    }
}
