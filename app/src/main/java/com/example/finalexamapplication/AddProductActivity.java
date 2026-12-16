package com.example.finalexamapplication;

import android.app.DatePickerDialog;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.InputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

import org.json.JSONObject;

public class AddProductActivity extends AppCompatActivity {

    // Product input fields
    EditText txtProductName, txtQuantity, txtPrice;
    EditText txtType, txtDiscount;

    // Discount date fields
    TextView txtStartDate, txtEndDate;

    // Buttons
    Button btnChooseImage, btnStartDate, btnEndDate, btnSave;

    ImageView imgProduct;
    Uri imageUri;

    FirebaseFirestore db;
    FirebaseAuth auth;

    private static final String CLOUD_NAME = "lwgwa0lu";
    private static final String UPLOAD_PRESET = "FinalExam";

    String startDate = "";
    String endDate = "";

    boolean isUploading = false;

    ActivityResultLauncher<String> imagePicker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_product);

        txtProductName = findViewById(R.id.txtProductName);
        txtQuantity = findViewById(R.id.txtQuantity);
        txtPrice = findViewById(R.id.txtPrice);
        txtType = findViewById(R.id.txtType);
        txtDiscount = findViewById(R.id.txtDiscount);

        txtStartDate = findViewById(R.id.txtStartDate);
        txtEndDate = findViewById(R.id.txtEndDate);

        imgProduct = findViewById(R.id.imgProduct);

        btnChooseImage = findViewById(R.id.btnChooseImage);
        btnStartDate = findViewById(R.id.btnStartDate);
        btnEndDate = findViewById(R.id.btnEndDate);
        btnSave = findViewById(R.id.btnSave);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        imagePicker = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        imageUri = uri;
                        imgProduct.setImageURI(uri);
                    }
                }
        );


        btnChooseImage.setOnClickListener(v ->
                imagePicker.launch("image/*"));


        btnStartDate.setOnClickListener(v ->
                selectDate(true));

        btnEndDate.setOnClickListener(v ->
                selectDate(false));


        btnSave.setOnClickListener(v ->
                validateAndUpload());
    }


    private void selectDate(boolean isStartDate) {

        Calendar calendar = Calendar.getInstance();

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, day) -> {

                    Calendar selected = Calendar.getInstance();
                    selected.set(year, month, day);

                    String date = new SimpleDateFormat(
                            "yyyy-MM-dd",
                            Locale.US
                    ).format(selected.getTime());

                    if (isStartDate) {
                        startDate = date;
                        txtStartDate.setText(date);
                    } else {
                        endDate = date;
                        txtEndDate.setText(date);
                    }
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        dialog.show();
    }


    private void validateAndUpload() {

        if (isUploading) {
            return;
        }

        String name = txtProductName.getText().toString().trim();
        String quantityText = txtQuantity.getText().toString().trim();
        String priceText = txtPrice.getText().toString().trim();
        String type = txtType.getText().toString().trim();
        String discountText = txtDiscount.getText().toString().trim();


        if (name.isEmpty() || quantityText.isEmpty()
                || priceText.isEmpty() || type.isEmpty()
                || imageUri == null) {

            Toast.makeText(this,
                    "Please complete all product fields and select an image",
                    Toast.LENGTH_LONG).show();

            return;
        }


        if (auth.getCurrentUser() == null) {
            Toast.makeText(this,
                    "Please login again",
                    Toast.LENGTH_LONG).show();
            return;
        }

        try {

            int quantity = Integer.parseInt(quantityText);
            double price = Double.parseDouble(priceText);

            double discount = discountText.isEmpty()
                    ? 0 : Double.parseDouble(discountText);


            if (quantity < 0 || price <= 0
                    || discount < 0 || discount > 100
                    || Double.isNaN(price)
                    || Double.isInfinite(price)
                    || Double.isNaN(discount)
                    || Double.isInfinite(discount)) {

                throw new IllegalArgumentException();
            }


            if (discount > 0) {

                if (startDate.isEmpty() || endDate.isEmpty()
                        || startDate.compareTo(endDate) > 0) {

                    Toast.makeText(this,
                            "Please enter valid discount dates",
                            Toast.LENGTH_LONG).show();

                    return;
                }
            }


            isUploading = true;
            btnSave.setEnabled(false);
            btnSave.setText("Uploading...");

            uploadImage(name, quantity, price, type, discount);

        } catch (Exception e) {

            Toast.makeText(this,
                    "Please enter valid quantity, price and discount",
                    Toast.LENGTH_LONG).show();
        }
    }


    private void uploadImage(String name, int quantity,
                             double price, String type,
                             double discount) {

        ExecutorService executor =
                Executors.newSingleThreadExecutor();

        executor.execute(() -> {

            try {

                // Read selected image
                InputStream inputStream =
                        getContentResolver().openInputStream(imageUri);

                if (inputStream == null) {
                    throw new IOException(
                            "Unable to read selected image");
                }

                ByteArrayOutputStream buffer =
                        new ByteArrayOutputStream();

                byte[] data = new byte[4096];
                int bytesRead;

                try {
                    while ((bytesRead = inputStream.read(data)) != -1) {
                        buffer.write(data, 0, bytesRead);
                    }
                } finally {
                    inputStream.close();
                }

                byte[] imageBytes = buffer.toByteArray();


                OkHttpClient client = new OkHttpClient();


                RequestBody imageBody = RequestBody.create(
                        MediaType.parse("image/*"),
                        imageBytes
                );


                RequestBody requestBody =
                        new MultipartBody.Builder()
                                .setType(MultipartBody.FORM)
                                .addFormDataPart(
                                        "file",
                                        "product.jpg",
                                        imageBody
                                )
                                .addFormDataPart(
                                        "upload_preset",
                                        UPLOAD_PRESET
                                )
                                .build();


                String uploadUrl =
                        "https://api.cloudinary.com/v1_1/"
                                + CLOUD_NAME
                                + "/image/upload";

                Request request = new Request.Builder()
                        .url(uploadUrl)
                        .post(requestBody)
                        .build();


                try (Response response =
                             client.newCall(request).execute()) {

                    if (!response.isSuccessful()) {

                        String error = response.body() != null
                                ? response.body().string()
                                : "Unknown upload error";

                        throw new IOException(error);
                    }

                    if (response.body() == null) {
                        throw new IOException(
                                "Empty Cloudinary response");
                    }


                    String responseData =
                            response.body().string();

                    JSONObject json =
                            new JSONObject(responseData);


                    String imageUrl =
                            json.getString("secure_url");


                    runOnUiThread(() -> {

                        saveProduct(
                                name,
                                quantity,
                                price,
                                type,
                                discount,
                                imageUrl
                        );

                    });
                }

            } catch (Exception e) {

                runOnUiThread(() -> {

                    isUploading = false;
                    btnSave.setEnabled(true);
                    btnSave.setText("Save Product");

                    Toast.makeText(this,
                            "Cloudinary Upload Failed: "
                                    + e.getMessage(),
                            Toast.LENGTH_LONG).show();

                });

            } finally {
                executor.shutdown();
            }
        });
    }


    private void saveProduct(String name, int quantity,
                             double price, String type,
                             double discount, String imageUrl) {

        if (auth.getCurrentUser() == null) {
            isUploading = false;
            btnSave.setEnabled(true);
            btnSave.setText("Save Product");

            Toast.makeText(this,
                    "Please login again",
                    Toast.LENGTH_LONG).show();
            return;
        }

        String uid = auth.getCurrentUser().getUid();

        String productId = db.collection("products")
                .document().getId();

        Map<String, Object> product = new HashMap<>();

        product.put("productId", productId);
        product.put("ownerId", uid);
        product.put("productName", name);
        product.put("quantity", quantity);
        product.put("price", price);
        product.put("type", type);
        product.put("imageUrl", imageUrl);
        product.put("discountPercent", discount);
        product.put("discountStartDate", startDate);
        product.put("discountEndDate", endDate);

        db.collection("products")
                .document(productId)
                .set(product)
                .addOnSuccessListener(unused -> {

                    isUploading = false;

                    Toast.makeText(this,
                            "Product Added Successfully",
                            Toast.LENGTH_SHORT).show();

                    finish();

                })
                .addOnFailureListener(e -> {

                    isUploading = false;
                    btnSave.setEnabled(true);
                    btnSave.setText("Save Product");

                    Toast.makeText(this,
                            "Failed to save product: "
                                    + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }
}
