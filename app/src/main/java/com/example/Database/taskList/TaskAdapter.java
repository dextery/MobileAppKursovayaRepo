package com.example.Database.taskList;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.graphics.Color;
import android.graphics.Paint;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Database.DAO.TaskDao;
import com.example.Database.Entity.TaskEntity;
import com.example.daylist.R;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    private final List<TaskEntity> tasks;
    private final TaskDao taskDao;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Runnable onProgressChanged;

    private static final int DONE_TEXT_COLOR = Color.parseColor("#9E9E9E");

    private int lastAnimatedPosition = -1;

    public TaskAdapter(List<TaskEntity> tasks, TaskDao taskDao, Runnable onProgressChanged) {
        this.tasks = tasks;
        this.taskDao = taskDao;
        this.onProgressChanged = onProgressChanged;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        TaskEntity task = tasks.get(position);

        holder.editText.setText(task.getText());
        holder.checkBox.setOnCheckedChangeListener(null);
        holder.checkBox.setChecked(task.isDone());
        applyStrikeThrough(holder, task.isDone(), false);

        if (holder.getAdapterPosition() > lastAnimatedPosition) {
            animateAppear(holder.itemView);
            lastAnimatedPosition = holder.getAdapterPosition();
        }

        holder.checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            task.setDone(isChecked);
            applyStrikeThrough(holder, isChecked, true);

            executor.execute(() -> {
                taskDao.update(task);
                if (onProgressChanged != null) {
                    ((Activity) buttonView.getContext())
                            .runOnUiThread(onProgressChanged);
                }
            });
        });

        holder.editText.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                task.setText(s.toString());
                executor.execute(() -> taskDao.update(task));
            }
        });


//        holder.btnDelete.setOnClickListener(v -> {
//            int adapterPosition = holder.getAdapterPosition();
//            if (adapterPosition == RecyclerView.NO_POSITION) return;
//
//            executor.execute(() -> {
//                task.setDone(false);
//                taskDao.update(task);
//                taskDao.delete(task);
//
//                if (onProgressChanged != null) {
//                    ((Activity) v.getContext()).runOnUiThread(onProgressChanged);
//                }
//            });
//
//            tasks.remove(adapterPosition);
//            notifyItemRemoved(adapterPosition);
//        });
        holder.btnDelete.setOnClickListener(v -> {
            int positionNow = holder.getAdapterPosition();
            if (positionNow == RecyclerView.NO_POSITION) return;

            animateRemove(holder, positionNow); // NEW
        });
    }

    @Override
    public int getItemCount() {
        return tasks.size();
    }

    static class TaskViewHolder extends RecyclerView.ViewHolder {

        CheckBox checkBox;
        EditText editText;
        ImageButton btnDelete;
        int defaultTextColor;

        TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            checkBox = itemView.findViewById(R.id.checkDone);
            editText = itemView.findViewById(R.id.editText);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            defaultTextColor = editText.getCurrentTextColor();
        }
    }

    private void applyStrikeThrough(TaskViewHolder holder, boolean isDone, boolean animate) {
        EditText text = holder.editText;

        int startColor = text.getCurrentTextColor();
        int endColor = isDone ? DONE_TEXT_COLOR : holder.defaultTextColor;

        if (isDone) {
            text.setPaintFlags(
                    text.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG
            );
        } else {
            text.setPaintFlags(
                    text.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG
            );
        }

        if (!animate) {
            text.setTextColor(endColor);
            return;
        }
        ValueAnimator animator = ValueAnimator.ofArgb(startColor, endColor);
        animator.setDuration(180);
        animator.addUpdateListener(a ->
                text.setTextColor((int) a.getAnimatedValue())
        );
        animator.start();
    }

    private void animateAppear(View view) {
        view.setAlpha(0f);
        view.setTranslationY(40f);
        view.setScaleX(0.95f);
        view.setScaleY(0.95f);

        view.animate()
                .alpha(1f)
                .translationY(0f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(220)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    private void animateRemove(TaskViewHolder holder, int position) {

        View itemView = holder.itemView;
        int initialHeight = itemView.getHeight();
        ValueAnimator heightAnimator =
                ValueAnimator.ofInt(initialHeight, 0);

        heightAnimator.addUpdateListener(anim -> {
            ViewGroup.LayoutParams lp = itemView.getLayoutParams();
            lp.height = (int) anim.getAnimatedValue();
            itemView.setLayoutParams(lp);
        });


        ObjectAnimator alphaAnimator =
                ObjectAnimator.ofFloat(itemView, View.ALPHA, 1f, 0f);

        AnimatorSet set = new AnimatorSet();
        set.setDuration(220);
        set.playTogether(heightAnimator, alphaAnimator);

        set.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {

                TaskEntity task = tasks.get(position);

                // --- БД ---
                executor.execute(() -> {
                    task.setDone(false);
                    taskDao.update(task);
                    taskDao.delete(task);

                    if (onProgressChanged != null) {
                        ((Activity) itemView.getContext())
                                .runOnUiThread(onProgressChanged);
                    }
                });

                // --- RecyclerView ---
                tasks.remove(position);
                notifyItemRemoved(position);
            }
        });

        set.start();
    }

}