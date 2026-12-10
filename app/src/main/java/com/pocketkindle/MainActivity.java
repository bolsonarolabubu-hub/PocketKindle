package com.pocketkindle;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.Bitmap;
import android.graphics.drawable.GradientDrawable;
import android.content.ContentValues;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserFactory;
import java.io.*;
import java.util.*;
import java.util.zip.*;

public class MainActivity extends Activity {
 private BookDb helper;
 private BookAdapter adapter;
 private ArrayList<BookItem> books=new ArrayList<BookItem>();
 private TextView countLabel;
 private static class BookItem {
  String title,author,path,cover;
  BookItem(String t,String a,String p,String c){title=t;author=a;path=p;cover=c;}
 }
 @Override public void onCreate(Bundle state) {
  super.onCreate(state);
  helper=new BookDb(this);
  LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setPadding(12,12,12,8);
  root.setBackgroundColor(Color.rgb(246,247,251));
  TextView heading=new TextView(this);heading.setText("Pocket Kindle");heading.setTextSize(25);heading.setTextColor(Color.rgb(31,41,55));heading.setTypeface(null,Typeface.BOLD);heading.setPadding(5,10,5,3);root.addView(heading);
  TextView subtitle=new TextView(this);subtitle.setText("Sua biblioteca pessoal");subtitle.setTextSize(13);subtitle.setTextColor(Color.rgb(107,114,128));subtitle.setPadding(6,0,6,12);root.addView(subtitle);
  LinearLayout actions=new LinearLayout(this);actions.setOrientation(0);
  Button scan=new Button(this);scan.setText("＋  Adicionar livros");scan.setTextColor(Color.WHITE);scan.setTextSize(14);scan.setBackgroundDrawable(pill(Color.rgb(55,103,190),12));actions.addView(scan,new LinearLayout.LayoutParams(0,46,1));
  countLabel=new TextView(this);countLabel.setGravity(Gravity.CENTER_VERTICAL);countLabel.setTextColor(Color.rgb(107,114,128));countLabel.setTextSize(12);countLabel.setPadding(10,0,4,0);actions.addView(countLabel);
  root.addView(actions);
  ListView list=new ListView(this);list.setDivider(null);list.setCacheColorHint(Color.TRANSPARENT);list.setSelector(android.R.color.transparent);list.setPadding(0,10,0,0);
  adapter=new BookAdapter();list.setAdapter(adapter);root.addView(list,new LinearLayout.LayoutParams(-1,0,1));
  setContentView(root);
  scan.setOnClickListener(new View.OnClickListener(){public void onClick(View v){scanBooks();loadBooks();}});
  list.setOnItemClickListener(new AdapterView.OnItemClickListener(){public void onItemClick(AdapterView<?> p,View v,int pos,long id){
   BookItem b=books.get(pos);Intent i=new Intent(MainActivity.this,EpubReader.class);i.putExtra("path",b.path);i.putExtra("title",b.title);startActivity(i);
  }});
  scanBooks();loadBooks();
 }
 private void scanBooks(){
  File[] dirs={new File("/sdcard/Books"),new File("/sdcard/Download"),new File("/sdcard")};
  SQLiteDatabase db=helper.getWritableDatabase();
  for(File dir:dirs){File[] fs=dir.listFiles();if(fs==null)continue;for(File f:fs)if(f.isFile()&&f.getName().toLowerCase().endsWith(".epub")){
   String title=f.getName().substring(0,f.getName().length()-5),cover=extractCover(f);
   ContentValues v=new ContentValues();v.put("title",title);v.put("author","Autor desconhecido");v.put("path",f.getAbsolutePath());v.put("coverPath",cover);
   db.insertWithOnConflict(BookDb.TABLE,null,v,SQLiteDatabase.CONFLICT_IGNORE);
   ContentValues update=new ContentValues();update.put("coverPath",cover);
   db.update(BookDb.TABLE,update,"path=?",new String[]{f.getAbsolutePath()});
  }}
  db.close();
 }
 private String extractCover(File epub){
  ZipFile z=null;
  try{
   z=new ZipFile(epub);
   String container=readEntry(z,"META-INF/container.xml");XmlPullParser p=parser(container);String opf=null;int ev;
   while((ev=p.next())!=XmlPullParser.END_DOCUMENT)if(ev==XmlPullParser.START_TAG&&"rootfile".equals(p.getName())){opf=attr(p,"full-path");break;}
   if(opf==null)return null;
   p=parser(readEntry(z,opf));HashMap<String,String> hrefs=new HashMap<String,String>();String coverId=null,coverHref=null;
   while((ev=p.next())!=XmlPullParser.END_DOCUMENT)if(ev==XmlPullParser.START_TAG){
    if("item".equals(p.getName())){
     String id=attr(p,"id"),href=attr(p,"href"),props=attr(p,"properties");
     if(id!=null&&href!=null)hrefs.put(id,href);
     if(props!=null&&props.contains("cover-image"))coverHref=href;
    }else if("meta".equals(p.getName())&&"cover".equals(attr(p,"name")))coverId=attr(p,"content");
   }
   if(coverHref==null&&coverId!=null)coverHref=hrefs.get(coverId);
   if(coverHref==null)return null;
   String entry=resolve(opf,coverHref);ZipEntry ze=z.getEntry(entry);if(ze==null)return null;
   String ext=entry.lastIndexOf('.')>=0?entry.substring(entry.lastIndexOf('.')):".img";
   File dir=new File(getFilesDir(),"covers");if(!dir.exists())dir.mkdirs();
   File out=new File(dir,Integer.toHexString(epub.getAbsolutePath().hashCode())+ext);
   InputStream in=z.getInputStream(ze);FileOutputStream fos=new FileOutputStream(out);byte[] buf=new byte[4096];int n;
   while((n=in.read(buf))>0)fos.write(buf,0,n);in.close();fos.close();return out.getAbsolutePath();
  }catch(Exception e){return null;}finally{if(z!=null)try{z.close();}catch(Exception ignored){}}
 }
 private String readEntry(ZipFile z,String name)throws Exception{
  ZipEntry e=z.getEntry(name);if(e==null)throw new Exception("EPUB inválido");InputStream in=z.getInputStream(e);ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] b=new byte[4096];int n;
  while((n=in.read(b))!=-1)out.write(b,0,n);in.close();return new String(out.toByteArray(),"UTF-8");
 }
 private XmlPullParser parser(String s)throws Exception{XmlPullParserFactory f=XmlPullParserFactory.newInstance();XmlPullParser p=f.newPullParser();p.setInput(new StringReader(s));return p;}
 private String attr(XmlPullParser p,String n){String v=p.getAttributeValue(null,n);if(v==null)for(int i=0;i<p.getAttributeCount();i++)if(n.equals(p.getAttributeName(i)))return p.getAttributeValue(i);return v;}
 private String resolve(String opf,String href){String base=opf.contains("/")?opf.substring(0,opf.lastIndexOf('/')+1):"";String[] a=(base+href).split("/");ArrayList<String> r=new ArrayList<String>();for(String s:a){if(s.equals("..")){if(!r.isEmpty())r.remove(r.size()-1);}else if(s.length()>0&&!s.equals("."))r.add(s);}StringBuilder b=new StringBuilder();for(String s:r){if(b.length()>0)b.append('/');b.append(s);}return b.toString();}
 private void loadBooks(){
  books.clear();SQLiteDatabase db=helper.getReadableDatabase();Cursor c=db.rawQuery("SELECT title,author,path,coverPath FROM "+BookDb.TABLE+" ORDER BY title COLLATE NOCASE",null);
  while(c.moveToNext())books.add(new BookItem(c.getString(0),c.getString(1),c.getString(2),c.getString(3)));
  c.close();db.close();adapter.notifyDataSetChanged();countLabel.setText(books.size()+" livro(s)");
 }
 private class BookAdapter extends BaseAdapter {
  public int getCount(){return books.size();}public Object getItem(int p){return books.get(p);}public long getItemId(int p){return p;}
  public View getView(int pos,View convert,ViewGroup parent){
   LinearLayout row;
   if(convert instanceof LinearLayout)row=(LinearLayout)convert;else{
    row=new LinearLayout(MainActivity.this);row.setOrientation(0);row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(10,10,10,10);row.setBackgroundDrawable(pill(Color.WHITE,12));
    ImageView cover=new ImageView(MainActivity.this);cover.setTag("cover");LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(58,82);cp.rightMargin=13;row.addView(cover,cp);
    LinearLayout info=new LinearLayout(MainActivity.this);info.setOrientation(1);info.setGravity(Gravity.CENTER_VERTICAL);
    TextView title=new TextView(MainActivity.this);title.setTag("title");title.setTextSize(15);title.setTypeface(null,Typeface.BOLD);title.setTextColor(Color.rgb(31,41,55));info.addView(title);
    TextView author=new TextView(MainActivity.this);author.setTag("author");author.setTextSize(12);author.setTextColor(Color.rgb(107,114,128));info.addView(author);
    row.addView(info,new LinearLayout.LayoutParams(0,-2,1));
    View line=new View(MainActivity.this);line.setBackgroundColor(Color.rgb(243,244,246));row.addView(line,new LinearLayout.LayoutParams(1,60));
   }
   BookItem b=books.get(pos);ImageView image=(ImageView)row.findViewWithTag("cover");TextView title=(TextView)row.findViewWithTag("title");TextView author=(TextView)row.findViewWithTag("author");
   title.setText(b.title);author.setText(b.author==null?"Autor desconhecido":b.author);
   Bitmap bm=null;if(b.cover!=null){BitmapFactory.Options o=new BitmapFactory.Options();o.inSampleSize=2;bm=BitmapFactory.decodeFile(b.cover,o);}
   if(bm!=null)image.setImageBitmap(bm);else{
    TextView placeholder=new TextView(MainActivity.this);placeholder.setText(b.title.length()>0?b.title.substring(0,1).toUpperCase():"L");
    placeholder.setTextColor(Color.WHITE);placeholder.setTextSize(25);placeholder.setGravity(Gravity.CENTER);
    GradientDrawable bg=new GradientDrawable();bg.setColor(Color.rgb(116+(pos*17)%55,91+(pos*13)%45,65+(pos*11)%35));bg.setCornerRadius(4);placeholder.setBackgroundDrawable(bg);
    image.setImageDrawable(bg);image.setBackgroundDrawable(bg);image.setImageResource(android.R.color.transparent);
    // Keep a simple generated cover when no EPUB cover is available.
    image.setImageBitmap(makePlaceholder(b.title,pos));
   }
   return row;
  }
 }
 private GradientDrawable pill(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(radius);return d;}\n private Bitmap makePlaceholder(String title,int pos){
  android.graphics.Bitmap bmp=Bitmap.createBitmap(124,172,Bitmap.Config.RGB_565);android.graphics.Canvas c=new android.graphics.Canvas(bmp);
  c.drawColor(Color.rgb(74+(pos*17)%55,112+(pos*13)%45,181+(pos*11)%35));
  android.graphics.Paint paint=new android.graphics.Paint(3);paint.setColor(Color.WHITE);paint.setTextAlign(android.graphics.Paint.Align.CENTER);paint.setTextSize(42);c.drawText(title.length()>0?title.substring(0,1).toUpperCase():"L",62,100,paint);return bmp;
 }
 @Override protected void onDestroy(){if(helper!=null)helper.close();super.onDestroy();}
}
