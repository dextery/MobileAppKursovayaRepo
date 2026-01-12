package com.example.Database.Entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "containers")
public class ContainerEntity {

    @PrimaryKey(autoGenerate = true)
    public int id;

    @NonNull
    public String name;


    public ContainerEntity(@NonNull String name) {
        this.name = name;
    }

    public int getId() {
        return id;
    }

    @NonNull
    public String getName() {
        return name;
    }


    public void setName(@NonNull String name) {
        this.name = name;
    }

}
