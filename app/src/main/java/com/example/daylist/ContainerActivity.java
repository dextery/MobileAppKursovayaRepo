package com.example.daylist;


import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.ColorUtils;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Database.AppDatabase;
import com.example.Database.DAO.TaskDao;
import com.example.Database.Entity.ContainerEntity;
import com.example.Database.Entity.TaskEntity;
import com.example.Database.taskList.TaskAdapter;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import com.example.Database.DAO.ContainerDao;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class ContainerActivity extends AppCompatActivity {
    private int containerId;

    private ContainerDao containerDao;
    private TaskDao taskDao;


    private ContainerEntity container;

    private EditText editContainerName;
    private RecyclerView recyclerTasks;
    private FloatingActionButton fabAddTask;


    private TextView progressCountText;
    private TextView progressPercentText;
    private ProgressBar progressBar;
    private MaterialCardView progressContainer;

    private boolean progressVisible = false;
    private boolean progressVisibleByScroll = false;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private static final int BLACK  = Color.parseColor("#212121");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_container);

        containerId = getIntent().getIntExtra("containerId", -1);
        if (containerId == -1) {
            finish();
            return;
        }

        int themeColor = getIntent().getIntExtra("theme_color", Color.parseColor("#6200EE"));
        View root = findViewById(android.R.id.content);
        int bgColor = (themeColor == BLACK) ? Color.WHITE : ColorUtils.setAlphaComponent(themeColor, 15);
        root.setBackgroundColor(bgColor);


        AppDatabase db = AppDatabase.getInstance(this);
        containerDao = db.containerDao();
        taskDao = db.taskDao();

        MaterialToolbar toolbar = findViewById(R.id.topAppBar);
        toolbar.setNavigationOnClickListener(v -> finish());

        editContainerName = findViewById(R.id.editContainerName);
        recyclerTasks = findViewById(R.id.recyclerTasks);
        progressContainer = findViewById(R.id.progressContainer);
        progressCountText = findViewById(R.id.textProgressCount);
        progressPercentText = findViewById(R.id.textProgressPercent);
        progressBar = findViewById(R.id.progressBar);
        progressBar.getProgressDrawable().setColorFilter(themeColor, PorterDuff.Mode.SRC_IN);
        fabAddTask = findViewById(R.id.fabAddTask);
        fabAddTask.setImageTintList(ColorStateList.valueOf(Color.WHITE));

        recyclerTasks.setLayoutManager(new LinearLayoutManager(this));
        recyclerTasks.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                if (taskDao == null) return;
                executor.execute(() -> {
                    int totalTasks = taskDao.countAll(containerId);
                    runOnUiThread(() -> {
                        if (totalTasks > 8) {
                            if (dy < 0) {
                                if (!progressVisibleByScroll) {
                                    findViewById(R.id.progressContainer).setVisibility(View.VISIBLE);
                                    progressVisibleByScroll = true;
                                }
                            } else if (dy > 0) {
                                if (progressVisibleByScroll) {
                                    findViewById(R.id.progressContainer).setVisibility(View.GONE);
                                    progressVisibleByScroll = false;
                                }
                            }
                        } else {
                            findViewById(R.id.progressContainer).setVisibility(View.VISIBLE);
                            progressVisibleByScroll = true;
                        }
                    });
                });
            }
        });

        executor.execute(() -> {
            container = containerDao.getById(containerId);

            runOnUiThread(() -> {
                editContainerName.setText(container.name);
                setupContainerNameListener();
                loadTasks();
                updateProgress();
            });
        });


        fabAddTask.setOnClickListener(v -> executor.execute(() -> {
            TaskEntity task = new TaskEntity(containerId, "Новая задача", false);
            taskDao.insert(task);
            loadTasks();
            updateProgress();
        }));
        fabAddTask.setBackgroundTintList(ColorStateList.valueOf(themeColor));
        fabAddTask.setImageTintList(ColorStateList.valueOf(Color.WHITE));
    }

//    private void showProgressBar() {
//        if (!progressVisible) {
//            progressContainer.setVisibility(View.VISIBLE);
//            progressContainer.animate().alpha(1f).setDuration(300).start();
//            progressVisible = true;
//        }
//    }
//
//    private void hideProgressBar() {
//        if (progressVisible) {
//            progressContainer.animate().alpha(0f).setDuration(300).withEndAction(() ->
//                    progressContainer.setVisibility(View.GONE)
//            ).start();
//            progressVisible = false;
//        }
//    }


    private void setupContainerNameListener() {
        editContainerName.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                container.name = s.toString();
                executor.execute(() -> containerDao.update(container));
            }
        });
    }
    private void loadTasks() {
        executor.execute(() -> {
            Runnable updateProgressRunnable = this::updateProgress;
            List<TaskEntity> tasks = taskDao.getByContainer(containerId);
            runOnUiThread(() -> recyclerTasks.setAdapter(
                    new TaskAdapter(tasks, taskDao, updateProgressRunnable)
            ));
            updateProgress();
        });
    }

    private void updateProgress() {
        executor.execute(() -> {
            int total = taskDao.countAll(containerId);
            int done = taskDao.countDone(containerId);
            int percent = (total == 0) ? 0 : (done * 100 / total);

            runOnUiThread(() -> {
                progressCountText.setText(done + " из " + total);
                progressPercentText.setText(percent + "%");

                progressBar.setMax(Math.max(total, 1));
                progressBar.setProgress(done);

                findViewById(R.id.progressContainer).setVisibility(View.VISIBLE);
            });
        });
    }
}
