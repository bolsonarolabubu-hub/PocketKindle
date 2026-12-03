package com.pocketkindle;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import java.io.File;
import java.util.ArrayList;

public class MainActivity extends Activity {
    private BookDb helper;
    private ArrayAdapter<String> adapter;
    private ArrayList<String> rows;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        helper = new BookDb(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(12, 12, 12, 12);

        TextView heading = new TextView(this);
        heading.setText("POCKET KINDLE");
        heading.setTextSize(24);
        root.addView(heading);

        Button scan = new Button(this);
        scan.setText("Procurar EPUBs");
        root.addView(scan);

        ListView list = new ListView(this);
        rows = new ArrayList<String>();
        adapter = new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, rows);
        list.setAdapter(adapter);
        root.addView(list, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(root);

        scan.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                scanBooks();
                loadBooks();
            }
        });
        loadBooks();
    }

    private void scanBooks() {
        File[] dirs = new File[] {
            new File("/sdcard/Books"),
            new File("/sdcard/Download"),
            new File("/sdcard")
        };
        SQLiteDatabase db = helper.getWritableDatabase();
        for (File dir : dirs) {
            File[] files = dir.listFiles();
            if (files == null) continue;
            for (File f : files) {
                if (f.isFile() && f.getName().toLowerCase().endsWith(".epub")) {
                    String title = f.getName().substring(0, f.getName().length() - 5);
                    android.content.ContentValues values = new android.content.ContentValues();
                    values.put("title", title);
                    values.put("author", "Autor desconhecido");
                    values.put("path", f.getAbsolutePath());
                    db.insertWithOnConflict(BookDb.TABLE, null, values, SQLiteDatabase.CONFLICT_IGNORE);
                }
            }
        }
        db.close();
    }

    private void loadBooks() {
        rows.clear();
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT title, author FROM " + BookDb.TABLE + " ORDER BY title", null);
        while (c.moveToNext()) rows.add(c.getString(0) + "\n" + c.getString(1));
        c.close();
        db.close();
        adapter.notifyDataSetChanged();
    }

    @Override protected void onDestroy() {
        if (helper != null) helper.close();
        super.onDestroy();
    }
}
