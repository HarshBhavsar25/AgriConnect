package com.example.farmerapp;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class MarketInsightAdapter extends RecyclerView.Adapter<MarketInsightAdapter.MarketInsightViewHolder> {

    private Context context;
    private List<CropInsight> cropInsightList;

    public MarketInsightAdapter(Context context, List<CropInsight> cropInsightList) {
        this.context = context;
        this.cropInsightList = cropInsightList;
    }

    @NonNull
    @Override
    public MarketInsightViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_market_insight, parent, false);
        return new MarketInsightViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MarketInsightViewHolder holder, int position) {
        CropInsight insight = cropInsightList.get(position);
        holder.textCropType.setText("Crop: " + insight.getCropType());
        holder.textAverageRate.setText("Avg Rate: ₹" + insight.getAverageRate());
    }

    @Override
    public int getItemCount() {
        return cropInsightList.size();
    }

    static class MarketInsightViewHolder extends RecyclerView.ViewHolder {
        TextView textCropType, textAverageRate;
        public MarketInsightViewHolder(@NonNull View itemView) {
            super(itemView);
            textCropType = itemView.findViewById(R.id.textCropType);
            textAverageRate = itemView.findViewById(R.id.textAverageRate);
        }
    }
}
