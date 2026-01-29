package com.example.farmerapp;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class RentContactActivity extends AppCompatActivity {

    private TextView tvFarmerEmail, tvFarmerPhone;
    private Button btnCall, btnEmail;

    private ImageView imageEquipmentDetail;
    private TextView tvEquipmentName, tvEquipmentDescription;

    private String farmerEmail;
    private String farmerPhone;
    private String equipmentName;
    private String equipmentDescription;
    private String equipmentImageBase64;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rent_contact);

        // Retrieve extras from the Intent
        farmerEmail = getIntent().getStringExtra("FARMER_EMAIL");
        farmerPhone = getIntent().getStringExtra("FARMER_PHONE");
        equipmentName = getIntent().getStringExtra("EQUIPMENT_NAME");
        equipmentDescription = getIntent().getStringExtra("EQUIPMENT_DESCRIPTION");
        equipmentImageBase64 = getIntent().getStringExtra("EQUIPMENT_IMAGE");

        // Initialize UI
        imageEquipmentDetail = findViewById(R.id.image_equipment_detail);
        tvEquipmentName = findViewById(R.id.tvEquipmentName);
        tvEquipmentDescription = findViewById(R.id.tvEquipmentDescription);

        tvFarmerEmail = findViewById(R.id.tvFarmerEmail);
        tvFarmerPhone = findViewById(R.id.tvFarmerPhone);
        btnCall = findViewById(R.id.btnCall);
        btnEmail = findViewById(R.id.btnEmail);

        // Display the equipment info
        if (equipmentName != null) {
            tvEquipmentName.setText(equipmentName);
        }
        if (equipmentDescription != null) {
            tvEquipmentDescription.setText(equipmentDescription);
        }
        if (equipmentImageBase64 != null && !equipmentImageBase64.isEmpty()) {
            byte[] decodedString = Base64.decode(equipmentImageBase64, Base64.DEFAULT);
            Bitmap decodedBitmap = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
            imageEquipmentDetail.setImageBitmap(decodedBitmap);
        }

        // Display farmer contact info
        tvFarmerEmail.setText("Email: " + farmerEmail);
        tvFarmerPhone.setText("Phone: " + farmerPhone);

        // Button to call farmer
        btnCall.setOnClickListener(v -> {
            // Use ACTION_DIAL to open dialer
            Intent callIntent = new Intent(Intent.ACTION_DIAL);
            callIntent.setData(Uri.parse("tel:" + farmerPhone));
            startActivity(callIntent);
        });

        // Button to email farmer
        btnEmail.setOnClickListener(v -> {
            Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
            emailIntent.setData(Uri.parse("mailto:" + farmerEmail));
            emailIntent.putExtra(Intent.EXTRA_SUBJECT, "Renting Inquiry");
            emailIntent.putExtra(Intent.EXTRA_TEXT,
                    "Hello, I am interested in renting your equipment: " + equipmentName + "\n\nDetails: " + equipmentDescription);

            startActivity(Intent.createChooser(emailIntent, "Send Email"));
        });
    }
}
