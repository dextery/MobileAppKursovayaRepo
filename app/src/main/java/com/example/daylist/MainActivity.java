package com.example.daylist;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;

import com.example.Database.DAO.ContainerDao;
import com.example.Database.DAO.TaskDao;
import com.example.Database.Entity.ContainerEntity;
import com.example.classes.ContainerAdapter;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import androidx.appcompat.widget.PopupMenu;
import androidx.appcompat.widget.SearchView;
import androidx.core.graphics.ColorUtils;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.daylist.databinding.ActivityMainBinding;

import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import com.example.Database.AppDatabase;

public class MainActivity extends AppCompatActivity {

    private AppBarConfiguration appBarConfiguration;
    private ActivityMainBinding binding;

    private RecyclerView recyclerContainers;
    private ContainerAdapter adapter;
    private ContainerDao containerDao;
    private TaskDao taskDao;
    private FloatingActionButton fabAdd;
    private SearchView searchView;

    private Executor executor = Executors.newSingleThreadExecutor();

    private static final String PREFS_NAME = "theme_prefs";
    private static final String KEY_COLOR = "toolbar_color";

    private int currentColor;

    MaterialToolbar toolbar;

    private static final int PURPLE = Color.parseColor("#5E35B1");
    private static final int BLUE   = Color.parseColor("#1E88E5");
    private static final int RED    = Color.parseColor("#C62828");
    private static final int YELLOW = Color.parseColor("#F9A825");
    private static final int ORANGE = Color.parseColor("#EF6C00");
    private static final int BLACK  = Color.parseColor("#212121");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        toolbar = findViewById(R.id.topAppBar);
        setSupportActionBar(toolbar);
        toolbar.setTitleTextColor(Color.WHITE);

        ViewCompat.setOnApplyWindowInsetsListener(toolbar, (v, insets) -> {
            int statusBarHeight =
                    insets.getInsets(WindowInsetsCompat.Type.statusBars()).top;

            v.setPadding(
                    v.getPaddingLeft(),
                    v.getPaddingTop()+statusBarHeight-100,
                    v.getPaddingRight(),
                    v.getPaddingBottom()
            );
            return insets;
        });

        AppDatabase db = AppDatabase.getInstance(this);
        containerDao = db.containerDao();
        taskDao = db.taskDao();

        recyclerContainers = findViewById(R.id.recyclerContainers);
        recyclerContainers.setLayoutManager(new GridLayoutManager(this, 2));
//        int spacing = getResources().getDimensionPixelSize(R.dimen.container_spacing);
        adapter = new ContainerAdapter(
                container -> {
                    Intent intent = new Intent(MainActivity.this, ContainerActivity.class);
                    intent.putExtra("containerId", container.id);
                    intent.putExtra("theme_color", currentColor);
                    startActivity(intent);
                },
                container -> {
                    showDeleteDialog(container);
                }
        );
        recyclerContainers.setAdapter(adapter);

        recyclerContainers.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);

                if (dy > 0 && fabAdd.isShown()) {
                    fabAdd.hide();
                } else if (dy < 0 && !fabAdd.isShown()) {
                    fabAdd.show();
                }
            }
        });

        searchView = findViewById(R.id.searchView);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                searchContainers(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                searchContainers(newText);
                return true;
            }
        });

        fabAdd = findViewById(R.id.fabAdd);
        fabAdd.setOnClickListener(v -> executor.execute(() -> {
            ContainerEntity container = new ContainerEntity("Новый контейнер");
            containerDao.insert(container);
            loadAllContainers();
        }));
        fabAdd.setImageTintList(ColorStateList.valueOf(Color.WHITE));
        loadAllContainers();
        restoreThemeColor();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAllContainers();
    }


    private void showDeleteDialog(ContainerEntity container) {
        new AlertDialog.Builder(this)
                .setTitle("Удалить контейнер?")
                .setMessage("Это действие невозможно отменить.")
                .setPositiveButton("Удалить", (dialog, which) -> {
                    Executors.newSingleThreadExecutor().execute(() -> {
                        containerDao.delete(container);
                        runOnUiThread(this::loadAllContainers);
                    });
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void loadAllContainers() {
        executor.execute(() -> {
            List<ContainerEntity> containers = containerDao.getAll();
            List<String> progressTexts = new ArrayList<>();

            for (ContainerEntity container : containers) {
                int done = taskDao.countDone(container.id);
                int total = taskDao.countAll(container.id);
                progressTexts.add(done + " / " + total);
            }

            runOnUiThread(() -> adapter.setContainers(containers, progressTexts));
        });
    }

    private void searchContainers(String query) {
        executor.execute(() -> {
            List<ContainerEntity> containers;

            if (query == null || query.trim().isEmpty()) {
                containers = containerDao.getAll();
            } else {
                containers = containerDao.search("%" + query + "%");
            }

            List<String> progressTexts = new ArrayList<>();

            for (ContainerEntity container : containers) {
                int done = taskDao.countDone(container.id);
                int total = taskDao.countAll(container.id);
                progressTexts.add(done + " / " + total);
            }

            runOnUiThread(() -> adapter.setContainers(containers, progressTexts));
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_theme) {
            showThemeMenu();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showThemeMenu() {

        PopupMenu popup = new PopupMenu(this, toolbar, Gravity.END);
        popup.getMenu().add("Фиолетовый");
        popup.getMenu().add("Синий");
        popup.getMenu().add("Красный");
        popup.getMenu().add("Жёлтый");
        popup.getMenu().add("Оранжевый");
        popup.getMenu().add("Чёрный");

        popup.setOnMenuItemClickListener(item -> {

            switch (item.getTitle().toString()) {
                case "Синий":
                    applyThemeColor(BLUE);
                    break;
                case "Красный":
                    applyThemeColor(RED);
                    break;
                case "Жёлтый":
                    applyThemeColor(YELLOW);
                    break;
                case "Оранжевый":
                    applyThemeColor(ORANGE);
                    break;
                case "Чёрный":
                    applyThemeColor(BLACK);
                    break;
                default:
                    applyThemeColor(PURPLE);
            }

            return true;
        });

        popup.show();
    }



    private void applyThemeColor(int color) {
        currentColor = color;

        toolbar.setBackgroundColor(color);
        fabAdd.setBackgroundTintList(ColorStateList.valueOf(color));
        applyBackgroundTint(color);

        adapter.setThemeColor(color);

        getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                .edit()
                .putInt(KEY_COLOR, color)
                .apply();
    }


    private void restoreThemeColor() {
        int savedColor = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                .getInt(KEY_COLOR, Color.parseColor("#6200EE"));

        applyThemeColor(savedColor);
    }

    private void applyBackgroundTint(int baseColor) {

        View root = findViewById(android.R.id.content);

        if (baseColor == BLACK) {
            root.setBackgroundColor(Color.parseColor("#FAFAFA")); // почти белый
            return;
        }

        int tinted = ColorUtils.setAlphaComponent(baseColor, 15); // ~6%
        root.setBackgroundColor(tinted);

    }

    @Override
    public boolean onSupportNavigateUp() {
        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_main);
        return NavigationUI.navigateUp(navController, appBarConfiguration)
                || super.onSupportNavigateUp();
    }


}