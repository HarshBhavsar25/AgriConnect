package com.example.farmerapp;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Base64;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.annotations.Nullable;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.io.ByteArrayOutputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;

public class Farmer_infofill extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 1;
    private ImageView profileImage;
    private EditText etName, etPhone, etCrops, etAge;
    private TextView etEmail; // non-editable

    private Bitmap profileBitmap;
    private FirebaseFirestore db;
    private DatabaseReference farmersRef;

    private String profileBase64 = null;
    private String userID;
    private String userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_farmer_infofill);

        EdgeToEdge.enable(this);

        // Retrieve userID & userEmail from intent
        userID = getIntent().getStringExtra("USER_ID");
        userEmail = getIntent().getStringExtra("USER_EMAIL");

        // Initialize Firebase
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        farmersRef = database.getReference("farmers");

        db = FirebaseFirestore.getInstance();

        // Initialize views
        profileImage = findViewById(R.id.profile_image);
        etName = findViewById(R.id.et_name);
        etPhone = findViewById(R.id.et_phone);
        etEmail = findViewById(R.id.et_email);
        etCrops = findViewById(R.id.et_crops);
        etAge = findViewById(R.id.et_age);

        // Display email & make it non-editable
        if (userEmail != null) {
            etEmail.setText(userEmail);
        }

        // If a farmer doc already exists for userID, fetch & prefill
        prefillFarmerInfo();

        findViewById(R.id.btn_select_photo).setOnClickListener(v -> openImageChooser());
        findViewById(R.id.btn_submit).setOnClickListener(v -> submitFarmerData());
    }

    private void prefillFarmerInfo() {
        if (userID == null) return; // no user ID, can't fetch

        DocumentReference farmerRef = db.collection("farmers").document(userID);
        farmerRef.get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        Farmer farmer = doc.toObject(Farmer.class);
                        if (farmer != null) {
                            // Fill UI fields
                            etName.setText(farmer.name);
                            etPhone.setText(farmer.phone);
                            etCrops.setText(farmer.crops);
                            etAge.setText(farmer.age);

                            // If there's a profilePhoto, decode it
                            if (farmer.profilePhoto != null && !farmer.profilePhoto.isEmpty()) {
                                profileBase64 = farmer.profilePhoto; // store for updating if needed
                                byte[] decodedBytes = Base64.decode(profileBase64, Base64.DEFAULT);
                                Bitmap decodedBitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
                                profileImage.setImageBitmap(decodedBitmap);
                            }
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to fetch farmer info: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void openImageChooser() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(Intent.createChooser(intent, "Select Profile Image"), PICK_IMAGE_REQUEST);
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
                Bitmap bitmap = BitmapFactory.decodeStream(inputStream);

                // Resize and compress the image
                Bitmap resizedBitmap = Bitmap.createScaledBitmap(bitmap, 800, 800, true);
                profileImage.setImageBitmap(resizedBitmap); // Show image

                // Encode to Base64
                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                resizedBitmap.compress(Bitmap.CompressFormat.JPEG, 80, byteArrayOutputStream);
                byte[] imageBytes = byteArrayOutputStream.toByteArray();
                profileBase64 = Base64.encodeToString(imageBytes, Base64.DEFAULT);

            } catch (FileNotFoundException e) {
                e.printStackTrace();
            }
        }
    }

    private void submitFarmerData() {
        String name = etName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String crops = etCrops.getText().toString().trim();
        String age = etAge.getText().toString().trim();

        if (validateInputs(name, phone, userEmail, crops, age)) {
            DocumentReference farmerRef = db.collection("farmers").document(userID);

            // Create or update a farmer record
            Farmer farmer = new Farmer(
                    userID,       // doc ID
                    name,
                    phone,
                    userEmail,
                    crops,
                    age,
                    profileBase64
            );

            farmerRef.set(farmer, SetOptions.merge())
                    .addOnSuccessListener(aVoid -> showSuccessMessage())
                    .addOnFailureListener(e -> showErrorMessage());
        }
    }

    private void showSuccessMessage() {
        Toast.makeText(this, "Farmer data submitted/updated successfully!", Toast.LENGTH_SHORT).show();
    }

    private void showErrorMessage() {
        Toast.makeText(this, "Failed to submit farmer data. Try again!", Toast.LENGTH_SHORT).show();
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

    // Farmer Model Class
    public static class Farmer {
        public String farmerId;    // same as userID
        public String name;
        public String phone;
        public String email;
        public String crops;
        public String age;
        public String profilePhoto; // base64

        public Farmer() {
            // empty constructor required for Firestore serialization
        }

        public Farmer(String farmerId, String name, String phone, String email,
                      String crops, String age, String profilePhoto) {
            this.farmerId = farmerId;
            this.name = name;
            this.phone = phone;
            this.email = email;
            this.crops = crops;
            this.age = age;
            this.profilePhoto = profilePhoto;
        }
    }
}
