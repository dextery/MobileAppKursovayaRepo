package com.example.Database.DAO;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.Database.Entity.ContainerEntity;

import java.util.List;

@Dao
public interface ContainerDao {
    @Insert
    long insert(ContainerEntity container);

    @Query("SELECT * FROM containers")
    List<ContainerEntity> getAll();

    @Update
    void update(ContainerEntity container);

    @Delete
    void delete(ContainerEntity container);

    @Query("SELECT * FROM containers WHERE id = :id LIMIT 1")
    ContainerEntity getById(int id);

    @Query("SELECT * FROM containers WHERE name LIKE :query")
    List<ContainerEntity> search(String query);
}
