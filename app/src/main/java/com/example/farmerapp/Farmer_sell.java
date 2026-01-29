package com.example.farmerapp;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Base64;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.database.annotations.Nullable;
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.ByteArrayOutputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;

public class Farmer_sell extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 1;
    private ImageView cropImage;
    private Spinner spinnerCrop;
    private EditText etRate, etQuantity;
    private Bitmap cropBitmap;
    private FirebaseFirestore db;

    // We'll store the user's email passed in via Intent
    private String userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_farmer_sell);

        // Retrieve email from Intent
        // Make sure the calling Activity sets this extra: intent.putExtra("USER_EMAIL", ...);
        userEmail = getIntent().getStringExtra("USER_EMAIL");

        // Initialize Firestore
        db = FirebaseFirestore.getInstance();

        // Initialize views
        cropImage = findViewById(R.id.crop_image);
        spinnerCrop = findViewById(R.id.spinner_crop);
        etRate = findViewById(R.id.et_rate);
        etQuantity = findViewById(R.id.et_quantity);

        // Set up Spinner with crop options (from your array in res/values/strings.xml)
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.crop_types,                // e.g. ["Wheat", "Rice", "Corn", ...]
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCrop.setAdapter(adapter);

        // Button to open image chooser
        findViewById(R.id.btn_upload_crop_image).setOnClickListener(v -> openImageChooser());

        // Button to submit crop details
        findViewById(R.id.btn_submit).setOnClickListener(v -> submitCropDetails());
    }

    private void openImageChooser() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(Intent.createChooser(intent, "Select Crop Image"), PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode,
                                    @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST &&
                resultCode == RESULT_OK &&
                data != null && data.getData() != null) {
            try {
                InputStream inputStream = getContentResolver().openInputStream(data.getData());
                cropBitmap = BitmapFactory.decodeStream(inputStream);
                cropImage.setImageBitmap(cropBitmap);
            } catch (FileNotFoundException e) {
                e.printStackTrace();
            }
        }
    }

    private void submitCropDetails() {
        // Read user input
        String cropType = spinnerCrop.getSelectedItem().toString();
        String rate = etRate.getText().toString().trim();
        String quantity = etQuantity.getText().toString().trim();

        // Validate required fields
        if (validateInputs(cropType, rate, quantity)) {
            // Convert image to Base64 if available
            String cropImageBase64 = "";
            if (cropBitmap != null) {
                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                cropBitmap.compress(Bitmap.CompressFormat.JPEG, 70, byteArrayOutputStream);
                byte[] byteArray = byteArrayOutputStream.toByteArray();
                cropImageBase64 = Base64.encodeToString(byteArray, Base64.DEFAULT);
            }

            // Create a Crop object including the farmer's email
            Crop crop = new Crop(
                    cropType,
                    rate,
                    quantity,
                    cropImageBase64,
                    userEmail  // store the farmer's email in the crop document
            );

            // Upload to Firestore
            db.collection("Crops")
                    .add(crop)
                    .addOnSuccessListener(documentReference -> {
                        Toast.makeText(
                                this,
                                "Crop details uploaded successfully!",
                                Toast.LENGTH_SHORT
                        ).show();
                        finish(); // close this activity
                    })
                    .addOnFailureListener(e -> Toast.makeText(
                            this,
                            "Failed to upload crop details: " + e.getMessage(),
                            Toast.LENGTH_SHORT
                    ).show());
        }
    }

    private boolean validateInputs(String... inputs) {
        for (String input : inputs) {
            if (input.isEmpty()) {
                Toast.makeText(this, "All fields are mandatory", Toast.LENGTH_SHORT).show();
                return false;
            }
        }
        return true;
    }

    // Crop Model Class
    // In Farmer_sell.java (inside or outside Farmer_sell, but typically a public static class)
    public static class Crop {
        private String cropType;
        private String rate;
        private String quantity;
        private String cropImage;
        private String farmerEmail; // NEW FIELD

        public Crop() {
            // needed for Firestore
        }

        public Crop(String cropType, String rate, String quantity, String cropImage, String farmerEmail) {
            this.cropType = cropType;
            this.rate = rate;
            this.quantity = quantity;
            this.cropImage = cropImage;
            this.farmerEmail = farmerEmail;
        }

        public String getCropType() {
            return cropType;
        }

        public String getRate() {
            return rate;
        }

        public String getQuantity() {
            return quantity;
        }

        public String getCropImage() {
            return cropImage;
        }

        public String getFarmerEmail() {
            return farmerEmail;
        }
    }

}
