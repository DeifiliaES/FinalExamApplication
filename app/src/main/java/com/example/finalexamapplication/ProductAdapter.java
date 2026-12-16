package com.example.finalexamapplication;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class ProductAdapter extends ArrayAdapter<ProductModel> {

    private String transactionDate;

    public ProductAdapter(Context context,
                          List<ProductModel> products,
                          String transactionDate) {

        super(context, 0, products);
        this.transactionDate = transactionDate;
    }

    public void setTransactionDate(String date) {
        this.transactionDate = date;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public View getView(int position,
                        @Nullable View convertView,
                        @NonNull ViewGroup parent) {

        if (convertView == null) {

            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.item_product, parent, false);
        }

        ImageView imgProduct =
                convertView.findViewById(R.id.imgProductItem);

        TextView txtName =
                convertView.findViewById(R.id.txtProductItemName);

        TextView txtQuantity =
                convertView.findViewById(R.id.txtProductItemQuantity);

        TextView txtNormalPrice =
                convertView.findViewById(R.id.txtNormalPrice);

        TextView txtDiscountPrice =
                convertView.findViewById(R.id.txtDiscountPrice);

        ProductModel product = getItem(position);

        if (product != null) {

            txtName.setText(product.getProductName());

            txtQuantity.setText(
                    "Quantity: " + product.getQuantity()
            );

            NumberFormat currency =
                    NumberFormat.getCurrencyInstance(
                            new Locale("id", "ID")
                    );

            double normalPrice = product.getPrice();

            txtNormalPrice.setText(
                    "Normal Price: " + currency.format(normalPrice)
            );

            double discount = product.getDiscountPercent();

            String start = product.getDiscountStartDate();
            String end = product.getDiscountEndDate();

            boolean discountActive =
                    discount > 0
                            && start != null
                            && end != null
                            && !start.isEmpty()
                            && !end.isEmpty()
                            && transactionDate.compareTo(start) >= 0
                            && transactionDate.compareTo(end) <= 0;

            if (discountActive) {

                double discountedPrice =
                        normalPrice * (1 - discount / 100);

                txtDiscountPrice.setVisibility(View.VISIBLE);

                txtDiscountPrice.setText(
                        discount + "% OFF: " +
                                currency.format(discountedPrice)
                );

            } else {

                txtDiscountPrice.setVisibility(View.GONE);
            }

            Glide.with(getContext())
                    .load(product.getImageUrl())
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .error(android.R.drawable.ic_menu_report_image)
                    .into(imgProduct);
        }

        return convertView;
    }
}
