package com.example.farmerapp;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class FarmerOrderAdapter extends RecyclerView.Adapter<FarmerOrderAdapter.OrdersViewHolder> {

    private Context context;
    private List<Order> orderList;

    public FarmerOrderAdapter(Context context, List<Order> orderList) {
        this.context = context;
        this.orderList = orderList;
    }

    @NonNull
    @Override
    public OrdersViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_farmer_order, parent, false);
        return new OrdersViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrdersViewHolder holder, int position) {
        Order order = orderList.get(position);

        // Display some order fields (customize these lines to your actual layout)
        holder.textCropType.setText("Crop: " + order.getCropType());
        holder.textRate.setText("Rate: ₹" + order.getRate());
        holder.textQuantity.setText("Qty: " + order.getQuantityOrdered());
        holder.textBuyerEmail.setText("Buyer: " + order.getBuyerEmail());

        // Clickable item => open email with buyer's email
        holder.itemView.setOnClickListener(v -> {
            String buyerEmail = order.getBuyerEmail();
            if (buyerEmail != null && !buyerEmail.isEmpty()) {
                // Open Gmail (or another mail client) with buyerEmail
                Intent emailIntent = new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:" + buyerEmail));
                // Optional: Add subject/body
                emailIntent.putExtra(Intent.EXTRA_SUBJECT, "Regarding your order");
                emailIntent.putExtra(Intent.EXTRA_TEXT, "Hello, I have a question about your order.");

                try {
                    context.startActivity(Intent.createChooser(emailIntent, "Send Email"));
                } catch (Exception e) {
                    Toast.makeText(context, "No email app found.", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(context, "Buyer email not available.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return orderList.size();
    }

    static class OrdersViewHolder extends RecyclerView.ViewHolder {
        TextView textCropType, textRate, textQuantity, textBuyerEmail;

        public OrdersViewHolder(@NonNull View itemView) {
            super(itemView);
            textCropType = itemView.findViewById(R.id.textCropType);
            textRate = itemView.findViewById(R.id.textRate);
            textQuantity = itemView.findViewById(R.id.textQuantity);
            textBuyerEmail = itemView.findViewById(R.id.textBuyerEmail);
        }
    }
}
