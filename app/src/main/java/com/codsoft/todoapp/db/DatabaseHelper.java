package com.codsoft.todoapp.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.codsoft.todoapp.model.Task;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "todo_db";
    private static final int DB_VERSION = 1;

    private static final String TABLE_TASKS = "tasks";
    private static final String COL_ID = "id";
    private static final String COL_TITLE = "title";
    private static final String COL_DESC = "description";
    private static final String COL_PRIORITY = "priority";
    private static final String COL_DUE_DATE = "due_date";
    private static final String COL_COMPLETED = "completed";

    private static final String CREATE_TABLE =
        "CREATE TABLE " + TABLE_TASKS + " (" +
        COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
        COL_TITLE + " TEXT NOT NULL, " +
        COL_DESC + " TEXT, " +
        COL_PRIORITY + " INTEGER DEFAULT 1, " +
        COL_DUE_DATE + " TEXT, " +
        COL_COMPLETED + " INTEGER DEFAULT 0)";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TASKS);
        onCreate(db);
    }

    public long insertTask(Task task) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_TITLE, task.getTitle());
        cv.put(COL_DESC, task.getDescription());
        cv.put(COL_PRIORITY, task.getPriority());
        cv.put(COL_DUE_DATE, task.getDueDate());
        cv.put(COL_COMPLETED, task.isCompleted() ? 1 : 0);
        long id = db.insert(TABLE_TASKS, null, cv);
        db.close();
        return id;
    }

    public List<Task> getAllTasks() {
        List<Task> tasks = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
            "SELECT * FROM " + TABLE_TASKS + " ORDER BY " + COL_PRIORITY + " DESC, " + COL_COMPLETED + " ASC",
            null
        );
        if (cursor.moveToFirst()) {
            do {
                Task t = new Task();
                t.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)));
                t.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(COL_TITLE)));
                t.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(COL_DESC)));
                t.setPriority(cursor.getInt(cursor.getColumnIndexOrThrow(COL_PRIORITY)));
                t.setDueDate(cursor.getString(cursor.getColumnIndexOrThrow(COL_DUE_DATE)));
                t.setCompleted(cursor.getInt(cursor.getColumnIndexOrThrow(COL_COMPLETED)) == 1);
                tasks.add(t);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return tasks;
    }

    public int updateTask(Task task) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_TITLE, task.getTitle());
        cv.put(COL_DESC, task.getDescription());
        cv.put(COL_PRIORITY, task.getPriority());
        cv.put(COL_DUE_DATE, task.getDueDate());
        cv.put(COL_COMPLETED, task.isCompleted() ? 1 : 0);
        int rows = db.update(TABLE_TASKS, cv, COL_ID + "=?", new String[]{String.valueOf(task.getId())});
        db.close();
        return rows;
    }

    public void deleteTask(int id) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_TASKS, COL_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
    }
}
