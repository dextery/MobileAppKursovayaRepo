package com.example.Database.Entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "tasks",
        foreignKeys = @ForeignKey(
                entity = ContainerEntity.class,
                parentColumns = "id",
                childColumns = "containerId",
                onDelete = ForeignKey.CASCADE
        ),
        indices = {@Index("containerId")}
)
public class TaskEntity {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private int containerId;
    private String text;
    private boolean isDone;

    public TaskEntity(int containerId, String text, boolean done) {
        this.containerId = containerId;
        this.text = text;
        this.isDone = done;
    }


    public int getId() {
        return id;
    }

    public String getText() {
        return text;
    }

    public boolean isDone() {
        return isDone;
    }

    public int getContainerId(){
        return containerId;
    }


    public void setText(String text) {
        this.text = text;
    }

    public void setId (int setId) {
        this.id = setId;
    }
    public void setDone(boolean done) {
        this.isDone = done;
    }
    public void setContainerId(int setId) {
        this.containerId = setId;
    }
}