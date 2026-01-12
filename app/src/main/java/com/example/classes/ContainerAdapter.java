package com.example.classes;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.graphics.ColorUtils;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Database.Entity.ContainerEntity;
import com.example.daylist.R;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

public class ContainerAdapter extends RecyclerView.Adapter<ContainerAdapter.ViewHolder>{
    private List<ContainerEntity> containers = new ArrayList<>();
    private OnClickListener onClickListener;
    private OnLongClickListener onLongClickListener;
    private List<String> progressTexts = new ArrayList<>();

    MaterialCardView containerCard;
    private int themeColor = Color.parseColor("#6200EE");

    public interface OnClickListener {
        void onClick(ContainerEntity container);
    }

    public interface OnLongClickListener {
        void onLongClick(ContainerEntity container);
    }

    public ContainerAdapter(OnClickListener clickListener, OnLongClickListener longClickListener) {
        this.onClickListener = clickListener;
        this.onLongClickListener = longClickListener;
    }

    public void setContainers(List<ContainerEntity> containers,
                        List<String> progressTexts) {
        this.containers = containers;
        this.progressTexts = progressTexts;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_container, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ContainerEntity container = containers.get(position);
        holder.title.setText(container.name);
        holder.progress.setText(progressTexts.get(position));
        holder.itemView.setOnClickListener(v -> {
            if (onClickListener != null) onClickListener.onClick(container);
        });

        holder.itemView.setOnLongClickListener(v -> {
            if (onLongClickListener != null) onLongClickListener.onLongClick(container);
            return true;
        });

        int backgroundColor;

        if (themeColor == Color.parseColor("#212121")) {
            backgroundColor = Color.parseColor("#FAFAFA");
            //backgroundColor = ColorUtils.setAlphaComponent(themeColor, 18);
        } else {
            //backgroundColor = ColorUtils.setAlphaComponent(themeColor, 18);
            backgroundColor = ColorUtils.blendARGB(themeColor, Color.WHITE, 0.92f);
        }

        holder.card.setCardBackgroundColor(backgroundColor);
        holder.card.setStrokeColor(themeColor);
        holder.card.setStrokeWidth(3);

    }

    @Override
    public int getItemCount() {
        return containers.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView card;
        TextView title;
        TextView progress;
        ViewHolder(View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.containerTitle);
            progress = itemView.findViewById(R.id.сontainerProgress);
            card = itemView.findViewById(R.id.containerCard);
        }
    }

    public void setThemeColor(int color) {
        this.themeColor = color;
        notifyDataSetChanged();
    }
}
