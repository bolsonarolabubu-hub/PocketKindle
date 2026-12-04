package com.pocketkindle;
import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import java.io.File;
import java.util.ArrayList;

public class MainActivity extends Activity {
 private BookDb helper; private ArrayAdapter<String> adapter;
 private ArrayList<String> rows, paths;
 @Override public void onCreate(Bundle state) {
  super.onCreate(state); helper=new BookDb(this);
  LinearLayout root=new LinearLayout(this); root.setOrientation(1); root.setPadding(12,12,12,12);
  TextView heading=new TextView(this); heading.setText("POCKET KINDLE"); heading.setTextSize(24); root.addView(heading);
  Button scan=new Button(this); scan.setText("Procurar EPUBs"); root.addView(scan);
  ListView list=new ListView(this); rows=new ArrayList<String>(); paths=new ArrayList<String>();
  adapter=new ArrayAdapter<String>(this,android.R.layout.simple_list_item_1,rows); list.setAdapter(adapter);
  root.addView(list,new LinearLayout.LayoutParams(-1,0,1)); setContentView(root);
  scan.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){scanBooks();loadBooks();}});
  list.setOnItemClickListener(new AdapterView.OnItemClickListener(){ public void onItemClick(AdapterView<?> p,View v,int pos,long id){
   Intent i=new Intent(MainActivity.this,EpubReader.class); i.putExtra("path",paths.get(pos)); i.putExtra("title",rows.get(pos)); startActivity(i);
  }});
  loadBooks();
 }
 private void scanBooks(){
  File[] dirs={new File("/sdcard/Books"),new File("/sdcard/Download"),new File("/sdcard")};
  SQLiteDatabase db=helper.getWritableDatabase();
  for(File dir:dirs){File[] fs=dir.listFiles(); if(fs==null)continue; for(File f:fs)if(f.isFile()&&f.getName().toLowerCase().endsWith(".epub")){
   android.content.ContentValues v=new android.content.ContentValues(); v.put("title",f.getName().substring(0,f.getName().length()-5)); v.put("author","Autor desconhecido"); v.put("path",f.getAbsolutePath());
   db.insertWithOnConflict(BookDb.TABLE,null,v,SQLiteDatabase.CONFLICT_IGNORE);
  }} db.close();
 }
 private void loadBooks(){
  rows.clear(); paths.clear(); SQLiteDatabase db=helper.getReadableDatabase();
  Cursor c=db.rawQuery("SELECT title,path FROM "+BookDb.TABLE+" ORDER BY title",null);
  while(c.moveToNext()){rows.add(c.getString(0));paths.add(c.getString(1));}
  c.close();db.close();adapter.notifyDataSetChanged();
 }
 @Override protected void onDestroy(){if(helper!=null)helper.close();super.onDestroy();}
}