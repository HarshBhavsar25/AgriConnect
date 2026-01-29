package com.example.farmerapp;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Base64;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;

import java.io.ByteArrayOutputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;

public class Farmer_rent extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 100;
    private ImageView equipmentImageView;
    private Spinner spinnerEquipmentType;
    private EditText etRentRate, etDescription;
    private Bitmap equipmentBitmap;

    private FirebaseFirestore db;
    private String farmerEmail;  // from Intent
    private String farmerPhone;  // from Intent

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_farmer_rent);

        // Retrieve farmer's email & phone from Intent
        farmerEmail = getIntent().getStringExtra("USER_EMAIL");
        farmerPhone = getIntent().getStringExtra("FARMER_PHONE");
        Log.d("FarmerRent", "Email: " + farmerEmail + ", Phone: " + farmerPhone);

        db = FirebaseFirestore.getInstance();

        equipmentImageView = findViewById(R.id.equipment_image);
        spinnerEquipmentType = findViewById(R.id.spinner_equipment_type);
        etRentRate = findViewById(R.id.et_rent_rate);
        etDescription = findViewById(R.id.et_description);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.equipment_types,
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerEquipmentType.setAdapter(adapter);

        findViewById(R.id.btn_upload_equipment_image).setOnClickListener(v -> openImageChooser());
        findViewById(R.id.btn_submit_equipment).setOnClickListener(v -> submitEquipment());
    }

    private void openImageChooser() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(
                Intent.createChooser(intent, "Select Equipment Image"),
                PICK_IMAGE_REQUEST
        );
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode,
                                    @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK
                && data != null && data.getData() != null) {
            try {
                InputStream inputStream = getContentResolver().openInputStream(data.getData());
                equipmentBitmap = BitmapFactory.decodeStream(inputStream);
                equipmentImageView.setImageBitmap(equipmentBitmap);
            } catch (FileNotFoundException e) {
                e.printStackTrace();
            }
        }
    }

    private void submitEquipment() {
        String equipmentType = spinnerEquipmentType.getSelectedItem().toString();
        String rentRate = etRentRate.getText().toString().trim();
        String description = etDescription.getText().toString().trim();

        // Validate
        if (!validateInputs(equipmentType, rentRate)) {
            return;
        }

        // Convert image to Base64 if present
        String equipmentImageBase64 = "";
        if (equipmentBitmap != null) {
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            equipmentBitmap.compress(Bitmap.CompressFormat.JPEG, 70, byteArrayOutputStream);
            byte[] byteArray = byteArrayOutputStream.toByteArray();
            equipmentImageBase64 = Base64.encodeToString(byteArray, Base64.DEFAULT);
        }

        // Create an Equipment object
        Equipment equipment = new Equipment(
                equipmentType,
                rentRate,
                description,
                equipmentImageBase64,
                farmerEmail,  // from intent
                farmerPhone   // from intent
        );

        // Save to Firestore in 'EquipmentRent'
        db.collection("EquipmentRent")
                .add(equipment)
                .addOnSuccessListener(docRef -> {
                    Toast.makeText(this, "Equipment listing added successfully!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to add equipment: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private boolean validateInputs(String equipmentType, String rentRate) {
        if (equipmentType.isEmpty() || rentRate.isEmpty()) {
            Toast.makeText(this, "Please select equipment type and rent rate!", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    // Equipment model
    public static class Equipment {
        private String equipmentType;
        private String rentRate;
        private String description;
        private String equipmentImage;
        private String farmerEmail;
        private String farmerPhone;

        public Equipment() { /* Firestore needs empty constructor */ }

        public Equipment(String equipmentType, String rentRate, String description,
                         String equipmentImage, String farmerEmail, String farmerPhone) {
            this.equipmentType = equipmentType;
            this.rentRate = rentRate;
            this.description = description;
            this.equipmentImage = equipmentImage;
            this.farmerEmail = farmerEmail;
            this.farmerPhone = farmerPhone;
        }

        public String getEquipmentType() { return equipmentType; }
        public String getRentRate() { return rentRate; }
        public String getDescription() { return description; }
        public String getEquipmentImage() { return equipmentImage; }
        public String getFarmerEmail() { return farmerEmail; }
        public String getFarmerPhone() { return farmerPhone; }
    }
}
