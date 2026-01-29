package com.example.farmerapp;

import android.content.Context;
import android.content.Intent;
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

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class EquipmentAdapter extends RecyclerView.Adapter<EquipmentAdapter.EquipmentViewHolder> {

    private Context context;
    private List<Farmer_rent.Equipment> equipmentList;

    public EquipmentAdapter(Context context, List<Farmer_rent.Equipment> equipmentList) {
        this.context = context;
        this.equipmentList = equipmentList;
    }

    @NonNull
    @Override
    public EquipmentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_equipment, parent, false);
        return new EquipmentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EquipmentViewHolder holder, int position) {
        Farmer_rent.Equipment eq = equipmentList.get(position);

        holder.textEquipmentType.setText(eq.getEquipmentType());
        holder.textRentRate.setText("Rent/Day: ₹" + eq.getRentRate());
        holder.textFarmerEmail.setText("Farmer: " + eq.getFarmerEmail());
        // If there's a description
        if (eq.getDescription() != null && !eq.getDescription().isEmpty()) {
            holder.textDescription.setText("Desc: " + eq.getDescription());
        } else {
            holder.textDescription.setText("No description");
        }

        // Decode Base64 equipment image if present
        if (eq.getEquipmentImage() != null && !eq.getEquipmentImage().isEmpty()) {
            byte[] decodedString = Base64.decode(eq.getEquipmentImage(), Base64.DEFAULT);
            Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
            holder.imageEquipment.setImageBitmap(decodedByte);
        } else {
            holder.imageEquipment.setImageResource(R.drawable.ic_profile_placeholder);
        }
        holder.btnRentEquipment.setOnClickListener(v -> {
            // eq is the current equipment item
            String farmerEmail = eq.getFarmerEmail();
            String farmerPhone = eq.getFarmerPhone();
            String equipmentName = eq.getEquipmentType();      // or eq.getEquipmentName() if you have a separate name field
            String equipmentDesc = eq.getDescription();
            String equipmentImage = eq.getEquipmentImage();    // base64 string

            Intent intent = new Intent(context, RentContactActivity.class);
            intent.putExtra("FARMER_EMAIL", farmerEmail);
            intent.putExtra("FARMER_PHONE", farmerPhone);
            intent.putExtra("EQUIPMENT_NAME", equipmentName);         // pass name
            intent.putExtra("EQUIPMENT_DESCRIPTION", equipmentDesc);  // pass description
            intent.putExtra("EQUIPMENT_IMAGE", equipmentImage);       // pass base64
            context.startActivity(intent);
        });

        // If you want a button for "Add to Cart" or "Rent"

    }

    @Override
    public int getItemCount() {
        return equipmentList.size();
    }

    static class EquipmentViewHolder extends RecyclerView.ViewHolder {
        ImageView imageEquipment;
        TextView textEquipmentType, textRentRate, textDescription, textFarmerEmail;
        Button btnRentEquipment;

        public EquipmentViewHolder(@NonNull View itemView) {
            super(itemView);
            imageEquipment = itemView.findViewById(R.id.image_equipment);
            textEquipmentType = itemView.findViewById(R.id.text_equipment_type);
            textRentRate = itemView.findViewById(R.id.text_rent_rate);
            textDescription = itemView.findViewById(R.id.text_description);
            textFarmerEmail = itemView.findViewById(R.id.text_farmer_email);
            btnRentEquipment = itemView.findViewById(R.id.btn_rent_equipment);
        }
    }
}
