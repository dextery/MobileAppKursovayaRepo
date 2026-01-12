package com.example.Database.DAO;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.Database.Entity.TaskEntity;

import java.util.List;

@Dao
public interface TaskDao {
    @Insert
    void insert(TaskEntity task);

    @Query("SELECT * FROM tasks WHERE containerId = :containerId")
    List<TaskEntity> getByContainer(int containerId);

    @Update
    void update(TaskEntity task);

    @Delete
    void delete(TaskEntity task);

    @Query("SELECT COUNT(*) FROM tasks WHERE containerId = :containerId")
    int countAll(int containerId);

    @Query("SELECT COUNT(*) FROM tasks WHERE containerId = :containerId AND IsDone = 1")
    int countDone(int containerId);
}
