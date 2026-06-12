package com.example.projekt;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.ViewHolder> {

    private final List<TaskData> taskList;
    private OnClickListener onClickListener;

    public TaskAdapter(List<TaskData> taskList) {
        this.taskList = taskList;
    }

    public interface OnClickListener {
        void onClick(int position, TaskData task);
    }

    public void setOnClickListener(OnClickListener onClickListener) {
        this.onClickListener = onClickListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View taskView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.rv_item_task, parent, false);
        return new ViewHolder(taskView);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TaskData task = taskList.get(position);

        holder.title.setText(task.title);
        holder.description.setText(task.description);

        if (task.deadline != null && !task.deadline.trim().isEmpty()) {
            holder.tvDeadline.setText(task.deadline);
            holder.tvDeadline.setVisibility(View.VISIBLE);
        } else {
            holder.tvDeadline.setVisibility(View.GONE);
        }

        updatePriorityUI(holder, task.priority);

        Glide.with(holder.itemView.getContext())
                .load(task.image)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.stat_notify_error)
                .into(holder.image);

        holder.relativeLayout.setOnClickListener(v -> {
            if (onClickListener != null) {
                onClickListener.onClick(position, task);
            }
        });
    }

    private void updatePriorityUI(ViewHolder holder, String priority) {
        if (priority == null) {
            holder.relativeLayout.setBackgroundColor(Color.WHITE);
            return;
        }

        String p = priority.toLowerCase().trim();
        holder.title.setTextColor(Color.BLACK);


        if (p.contains("high") || p.contains("visok")) {
            holder.relativeLayout.setBackgroundColor(Color.parseColor("#FFCDD2"));
        } else if (p.contains("medium") || p.contains("srednji")) {
            holder.relativeLayout.setBackgroundColor(Color.parseColor("#FFF9C4"));
        } else if (p.contains("low") || p.contains("nizak")) {
            holder.relativeLayout.setBackgroundColor(Color.parseColor("#C8E6C9"));
        } else {
            holder.relativeLayout.setBackgroundColor(Color.WHITE);
        }
    }

    @Override
    public int getItemCount() {
        return taskList != null ? taskList.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        public final TextView title;
        public final TextView description;
        public final TextView tvDeadline;
        public final ImageView image;
        public final RelativeLayout relativeLayout;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.tvTitle);
            description = itemView.findViewById(R.id.tvDescription);
            tvDeadline = itemView.findViewById(R.id.tvDeadline);
            image = itemView.findViewById(R.id.ivImage);
            relativeLayout = itemView.findViewById(R.id.rlItem);
        }
    }
}