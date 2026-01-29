package com.example.farmerapp;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class CropAdapter extends RecyclerView.Adapter<CropAdapter.CropViewHolder> {

    private Context context;
    private List<Farmer_sell.Crop> cropList;

    public CropAdapter(Context context, List<Farmer_sell.Crop> cropList) {
        this.context = context;
        this.cropList = cropList;
    }

    @NonNull
    @Override
    public CropViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_crop, parent, false);
        return new CropViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CropViewHolder holder, int position) {
        Farmer_sell.Crop crop = cropList.get(position);

        // Display crop info
        holder.textCropType.setText(crop.getCropType());
        holder.textRate.setText("Rate: ₹" + crop.getRate());
        holder.textQuantity.setText("Quantity: " + crop.getQuantity() + " kg");

        // Decode Base64 image if present
        if (crop.getCropImage() != null && !crop.getCropImage().isEmpty()) {
            byte[] decodedString = Base64.decode(crop.getCropImage(), Base64.DEFAULT);
            Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
            holder.imageCrop.setImageBitmap(decodedByte);
        } else {
            holder.imageCrop.setImageResource(R.drawable.ic_profile_placeholder);
        }

        // Add to Cart button
        holder.btnAddToCart.setOnClickListener(v -> {
            String selectedQuantity = holder.etSelectedQuantity.getText().toString().trim();
            if (selectedQuantity.isEmpty()) {
                Toast.makeText(context, "Please enter quantity", Toast.LENGTH_SHORT).show();
                return;
            }

            int requestedQty = Integer.parseInt(selectedQuantity);
            int availableQty = Integer.parseInt(crop.getQuantity());

            if (requestedQty > availableQty) {
                Toast.makeText(context, "Selected quantity exceeds available stock", Toast.LENGTH_SHORT).show();
            } else {
                // FIVE parameters for CartItem: (cropType, rate, quantity, cropImage, farmerEmail)
                CartManager.getInstance().addItem(new CartItem(
                        crop.getCropType(),
                        crop.getRate(),
                        selectedQuantity,
                        crop.getCropImage(),
                        crop.getFarmerEmail()  // pass the farmer's email here
                ));
                Toast.makeText(context, "Added to cart", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return cropList.size();
    }

    public static class CropViewHolder extends RecyclerView.ViewHolder {
        TextView textCropType, textRate, textQuantity;
        ImageView imageCrop;
        EditText etSelectedQuantity;
        Button btnAddToCart;

        public CropViewHolder(@NonNull View itemView) {
            super(itemView);
            textCropType = itemView.findViewById(R.id.text_crop_type);
            textRate = itemView.findViewById(R.id.text_rate);
            textQuantity = itemView.findViewById(R.id.text_quantity);
            imageCrop = itemView.findViewById(R.id.image_crop);
            etSelectedQuantity = itemView.findViewById(R.id.et_selected_quantity);
            btnAddToCart = itemView.findViewById(R.id.btn_add_to_cart);
        }
    }
}
