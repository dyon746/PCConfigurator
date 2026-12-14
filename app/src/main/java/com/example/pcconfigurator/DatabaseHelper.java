package com.example.pcconfigurator;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {
    public DatabaseHelper(Context context) {
        super(context, "pc_configurator.db", null, 1);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE components (id INTEGER PRIMARY KEY, type TEXT NOT NULL, brand TEXT NOT NULL, name TEXT NOT NULL, watts INTEGER NOT NULL, minimum INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE builds (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, cpu_id INTEGER NOT NULL REFERENCES components(id), gpu_id INTEGER NOT NULL REFERENCES components(id), psu INTEGER NOT NULL)");
        seed(db, 1, "CPU", "Intel", "Core i5-12400F", 117, 0);
        seed(db, 2, "CPU", "Intel", "Core i5-13400F", 148, 0);
        seed(db, 3, "CPU", "Intel", "Core i5-13600K", 181, 0);
        seed(db, 4, "CPU", "Intel", "Core i7-13700K", 253, 0);
        seed(db, 5, "CPU", "AMD", "Ryzen 5 5600X", 88, 0);
        seed(db, 6, "CPU", "AMD", "Ryzen 5 7600", 88, 0);
        seed(db, 7, "CPU", "AMD", "Ryzen 7 7700X", 142, 0);
        seed(db, 8, "CPU", "AMD", "Ryzen 7 7800X3D", 162, 0);
        seed(db, 9, "GPU", "NVIDIA", "GeForce RTX 4060", 115, 550);
        seed(db, 10, "GPU", "NVIDIA", "GeForce RTX 4060 Ti", 160, 550);
        seed(db, 11, "GPU", "NVIDIA", "GeForce RTX 4070", 200, 650);
        seed(db, 12, "GPU", "NVIDIA", "GeForce RTX 4080 SUPER", 320, 750);
        seed(db, 13, "GPU", "Radeon", "Radeon RX 6600", 132, 450);
        seed(db, 14, "GPU", "Radeon", "Radeon RX 6700 XT", 230, 650);
        seed(db, 15, "GPU", "Radeon", "Radeon RX 7800 XT", 263, 700);
        seed(db, 16, "GPU", "Radeon", "Radeon RX 7900 XTX", 355, 800);
    }

    private void seed(SQLiteDatabase db, long id, String type, String brand, String name, int watts, int minimum) {
        db.execSQL("INSERT INTO components VALUES (?, ?, ?, ?, ?, ?)", new Object[]{id, type, brand, name, watts, minimum});
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {}

    private Component readComponent(Cursor c) {
        return new Component(c.getLong(0), c.getString(1), c.getString(2), c.getString(3), c.getInt(4), c.getInt(5));
    }

    public Component component(long id) {
        try (Cursor c = getReadableDatabase().rawQuery("SELECT * FROM components WHERE id = ?", new String[]{String.valueOf(id)})) {
            return c.moveToFirst() ? readComponent(c) : null;
        }
    }

    public List<Component> catalog(String type, String brand, String search, boolean descending) {
        List<Component> result = new ArrayList<>();
        String order = descending ? "watts DESC, name ASC" : "watts ASC, name ASC";
        try (Cursor c = getReadableDatabase().rawQuery("SELECT * FROM components WHERE type = ? AND brand = ? ORDER BY " + order, new String[]{type, brand})) {
            String query = search.trim().toLowerCase(Locale.ROOT);
            while (c.moveToNext()) {
                Component item = readComponent(c);
                if ((item.brand + " " + item.name).toLowerCase(Locale.ROOT).contains(query)) result.add(item);
            }
        }
        return result;
    }

    public long save(String name, Component cpu, Component gpu, int psu) {
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("cpu_id", cpu.id);
        values.put("gpu_id", gpu.id);
        values.put("psu", psu);
        return getWritableDatabase().insertOrThrow("builds", null, values);
    }

    public List<SavedBuild> builds() {
        List<SavedBuild> result = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery("SELECT * FROM builds ORDER BY id DESC", null)) {
            while (c.moveToNext()) result.add(readBuild(c));
        }
        return result;
    }

    private SavedBuild readBuild(Cursor c) {
        return new SavedBuild(c.getLong(0), c.getString(1), component(c.getLong(2)), component(c.getLong(3)), c.getInt(4));
    }

    public SavedBuild build(long id) {
        try (Cursor c = getReadableDatabase().rawQuery("SELECT * FROM builds WHERE id = ?", new String[]{String.valueOf(id)})) {
            return c.moveToFirst() ? readBuild(c) : null;
        }
    }

    public void rename(long id, String name) {
        ContentValues values = new ContentValues();
        values.put("name", name);
        getWritableDatabase().update("builds", values, "id = ?", new String[]{String.valueOf(id)});
    }

    public void delete(long id) {
        getWritableDatabase().delete("builds", "id = ?", new String[]{String.valueOf(id)});
    }
}
