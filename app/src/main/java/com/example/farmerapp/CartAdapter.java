    package com.example.farmerapp;

    import android.content.Context;
    import android.graphics.Bitmap;
    import android.graphics.BitmapFactory;
    import android.util.Base64;
    import android.view.LayoutInflater;
    import android.view.View;
    import android.view.ViewGroup;
    import android.widget.ImageView;
    import android.widget.TextView;

    import androidx.annotation.NonNull;
    import androidx.recyclerview.widget.RecyclerView;

    import java.util.List;

    public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

        private Context context;
        private List<CartItem> cartItems;

        public CartAdapter(Context context, List<CartItem> cartItems) {
            this.context = context;
            this.cartItems = cartItems;
        }

        @NonNull
        @Override
        public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(context).inflate(R.layout.item_cart, parent, false);
            return new CartViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
            CartItem item = cartItems.get(position);
            holder.textCropType.setText(item.getCropType());
            holder.textRate.setText("Rate: ₹" + item.getRate());
            holder.textQuantity.setText("Quantity: " + item.getQuantity() + " kg");

            // Decode Base64 image and set it to ImageView
            if (item.getCropImage() != null && !item.getCropImage().isEmpty()) {
                byte[] decodedString = Base64.decode(item.getCropImage(), Base64.DEFAULT);
                Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                holder.imageCrop.setImageBitmap(decodedByte);
            } else {
                holder.imageCrop.setImageResource(R.drawable.ic_profile_placeholder); // Placeholder image if no image is available
            }
        }

        @Override
        public int getItemCount() {
            return cartItems.size();
        }

        public static class CartViewHolder extends RecyclerView.ViewHolder {
            TextView textCropType, textRate, textQuantity;
            ImageView imageCrop;

            public CartViewHolder(@NonNull View itemView) {
                super(itemView);
                textCropType = itemView.findViewById(R.id.text_crop_type);
                textRate = itemView.findViewById(R.id.text_rate);
                textQuantity = itemView.findViewById(R.id.text_quantity);
                imageCrop = itemView.findViewById(R.id.image_crop);
            }
        }
    }