package com.pocketkindle;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class BookDb extends SQLiteOpenHelper {
    public static final String TABLE = "books";

    public BookDb(Context context) {
        super(context, "pocketkindle.db", null, 1);
    }

    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE +
            " (_id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT, author TEXT, path TEXT UNIQUE)");
    }

    @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) { }
}
