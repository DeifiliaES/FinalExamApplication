package com.example.finalexamapplication;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class ViewProductActivity extends AppCompatActivity {

    ListView listProducts;

    Button btnChooseTransactionDate;

    TextView txtTransactionDate;

    FirebaseFirestore db;
    FirebaseAuth auth;

    List<ProductModel> productList;

    ProductAdapter adapter;

    String transactionDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_product);

        listProducts = findViewById(R.id.listProducts);

        btnChooseTransactionDate =
                findViewById(R.id.btnChooseTransactionDate);

        txtTransactionDate =
                findViewById(R.id.txtTransactionDate);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        productList = new ArrayList<>();

        transactionDate = new SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.US
        ).format(Calendar.getInstance().getTime());

        txtTransactionDate.setText(
                "Transaction Date: " + transactionDate
        );

        adapter = new ProductAdapter(
                this,
                productList,
                transactionDate
        );

        listProducts.setAdapter(adapter);

        btnChooseTransactionDate.setOnClickListener(v ->
                chooseTransactionDate());

        loadProducts();
    }

    private void chooseTransactionDate() {

        Calendar calendar = Calendar.getInstance();

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, day) -> {

                    Calendar selected = Calendar.getInstance();
                    selected.set(year, month, day);

                    transactionDate = new SimpleDateFormat(
                            "yyyy-MM-dd",
                            Locale.US
                    ).format(selected.getTime());

                    txtTransactionDate.setText(
                            "Transaction Date: " + transactionDate
                    );

                    adapter.setTransactionDate(transactionDate);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        dialog.show();
    }

    private void loadProducts() {

        if (auth.getCurrentUser() == null) {
            Toast.makeText(this,
                    "Please login first",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        String uid = auth.getCurrentUser().getUid();

        db.collection("products")
                .whereEqualTo("ownerId", uid)
                .get()
                .addOnCompleteListener(task -> {

                    if (task.isSuccessful()) {

                        productList.clear();

                        for (QueryDocumentSnapshot document
                                : task.getResult()) {

                            ProductModel product =
                                    document.toObject(ProductModel.class);

                            productList.add(product);
                        }

                        adapter.notifyDataSetChanged();

                        if (productList.isEmpty()) {
                            Toast.makeText(this,
                                    "No products found",
                                    Toast.LENGTH_SHORT).show();
                        }

                    } else {

                        Toast.makeText(this,
                                "Failed to load products",
                                Toast.LENGTH_LONG).show();
                    }
                });
    }
}
