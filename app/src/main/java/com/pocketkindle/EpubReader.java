package com.pocketkindle;
import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.MotionEvent;
import android.view.WindowManager;
import android.widget.*;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserFactory;
import java.io.*;
import java.util.*;
import java.util.zip.*;

public class EpubReader extends Activity {
 private static final int PAGE_CHARS=520;
 private String path, text="";
 private int page=0,count=1,fontSize=19;
 private boolean sepia=false, fullScreen=false;
 private TextView body,label;
 private Button back,next;
 private LinearLayout root;
 private ScrollView scroll;
 private SharedPreferences prefs;
 private float touchStartX,touchStartY;

 @Override public void onCreate(Bundle b){
  super.onCreate(b);
  path=getIntent().getStringExtra("path");
  String title=getIntent().getStringExtra("title");
  prefs=getSharedPreferences("reading",0);
  fontSize=prefs.getInt("fontSize",19);
  sepia=prefs.getBoolean("sepia",false);
  root=new LinearLayout(this);root.setOrientation(1);root.setPadding(10,8,10,8);root.setBackgroundColor(0xfff6f7fb);
  TextView head=new TextView(this);head.setText(title==null?"Livro":title);head.setTextSize(17);head.setTextColor(0xff1f2937);head.setTypeface(null,android.graphics.Typeface.BOLD);head.setPadding(5,7,5,10);root.addView(head);
  scroll=new ScrollView(this);
  body=new TextView(this);body.setTextSize(fontSize);body.setTextColor(0xff273244);body.setTypeface(android.graphics.Typeface.create("sans-serif",android.graphics.Typeface.NORMAL));body.setLineSpacing(6,1.08f);body.setPadding(12,14,12,14);scroll.addView(body);
  root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
  scroll.setOnTouchListener(new View.OnTouchListener(){
   public boolean onTouch(View v,MotionEvent event){
    if(event.getAction()==MotionEvent.ACTION_DOWN){touchStartX=event.getX();touchStartY=event.getY();}
    else if(event.getAction()==MotionEvent.ACTION_UP){
     float dx=event.getX()-touchStartX,dy=event.getY()-touchStartY;
     if(Math.abs(dx)>90&&Math.abs(dx)>Math.abs(dy)*1.3f){
      if(dx<0&&page+1<count){page++;showPage();}
      else if(dx>0&&page>0){page--;showPage();}
      return true;
     }
    }
    return false;
   }
  });

  LinearLayout tools=new LinearLayout(this);tools.setOrientation(LinearLayout.HORIZONTAL);
  Button smaller=new Button(this);smaller.setText("A−");styleButton(smaller);
  Button larger=new Button(this);larger.setText("A+");styleButton(larger);
  Button tone=new Button(this);tone.setText(sepia?"Claro":"Creme");styleButton(tone);
  Button screen=new Button(this);screen.setText("Tela cheia");styleButton(screen);
  tools.addView(smaller,new LinearLayout.LayoutParams(0,-2,1));
  tools.addView(larger,new LinearLayout.LayoutParams(0,-2,1));
  tools.addView(tone,new LinearLayout.LayoutParams(0,-2,1));
  tools.addView(screen,new LinearLayout.LayoutParams(0,-2,1));
  root.addView(tools);

  LinearLayout bar=new LinearLayout(this);
  back=new Button(this);back.setText("Voltar");styleButton(back);
  next=new Button(this);next.setText("Avançar");styleButton(next);
  label=new TextView(this);label.setGravity(17);label.setTextColor(0xff6b7280);label.setTextSize(12);
  bar.addView(back,new LinearLayout.LayoutParams(0,-2,1));
  bar.addView(label,new LinearLayout.LayoutParams(0,-2,1));
  bar.addView(next,new LinearLayout.LayoutParams(0,-2,1));
  root.addView(bar);
  setContentView(root);
  applyAppearance();

  smaller.setOnClickListener(new View.OnClickListener(){public void onClick(View v){if(fontSize>14){fontSize--;saveSettings();applyAppearance();}}});
  larger.setOnClickListener(new View.OnClickListener(){public void onClick(View v){if(fontSize<30){fontSize++;saveSettings();applyAppearance();}}});
  tone.setOnClickListener(new View.OnClickListener(){public void onClick(View v){sepia=!sepia;tone.setText(sepia?"Claro":"Sépia");saveSettings();applyAppearance();}});
  screen.setOnClickListener(new View.OnClickListener(){public void onClick(View v){fullScreen=!fullScreen;setFullScreen(fullScreen);screen.setText(fullScreen?"Mostrar barra":"Tela cheia");}});
  back.setOnClickListener(new View.OnClickListener(){public void onClick(View v){if(page>0){page--;showPage();}}});
  next.setOnClickListener(new View.OnClickListener(){public void onClick(View v){if(page+1<count){page++;showPage();}}});
  try{
   text=loadEpub(path);
   if(text.length()==0)throw new Exception("Não encontrei texto neste EPUB.");
   count=Math.max(1,(text.length()+PAGE_CHARS-1)/PAGE_CHARS);
   page=prefs.getInt("p"+path.hashCode(),0);if(page>=count)page=0;
   showPage();
  }catch(Exception e){
   Toast.makeText(this,"Erro ao abrir EPUB: "+e.getMessage(),Toast.LENGTH_LONG).show();
   finish();
  }
 }
 private void styleButton(Button b){b.setTextColor(0xff374151);b.setTextSize(12);android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable();d.setColor(0xffe9edf5);d.setCornerRadius(12);b.setBackgroundDrawable(d);}\n private void saveSettings(){
  prefs.edit().putInt("fontSize",fontSize).putBoolean("sepia",sepia).commit();
 }
 private void applyAppearance(){
  body.setTextSize(fontSize);
  if(sepia){
   root.setBackgroundColor(0xfff1e4c8);
   scroll.setBackgroundColor(0xfff1e4c8);
   body.setTextColor(0xff493b2b);
  }else{
   root.setBackgroundColor(0xfffafafa);
   scroll.setBackgroundColor(0xfffafafa);
   body.setTextColor(0xff222222);
  }
 }
 private void setFullScreen(boolean enabled){
  if(enabled)getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,WindowManager.LayoutParams.FLAG_FULLSCREEN);
  else getWindow().clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
 }
 private void showPage(){
  int s=page*PAGE_CHARS,e=Math.min(text.length(),s+PAGE_CHARS);
  if(e<text.length()){int k=text.lastIndexOf(' ',e);if(k>s+80)e=k;}
  body.setText(text.substring(s,e).trim());
  label.setText((page+1)+" / "+count);
  back.setEnabled(page>0);next.setEnabled(page+1<count);
  prefs.edit().putInt("p"+path.hashCode(),page).commit();
 }
 private String loadEpub(String file)throws Exception{
  ZipFile z=new ZipFile(file);
  try{
   String c=entry(z,"META-INF/container.xml"),opfPath=null;
   XmlPullParser p=parser(c);int ev;
   while((ev=p.next())!=XmlPullParser.END_DOCUMENT)
    if(ev==XmlPullParser.START_TAG&&"rootfile".equals(p.getName())){opfPath=attr(p,"full-path");break;}
   if(opfPath==null)throw new Exception("Arquivo EPUB inválido");
   p=parser(entry(z,opfPath));
   HashMap<String,String> manifest=new HashMap<String,String>();
   ArrayList<String> spine=new ArrayList<String>();
   while((ev=p.next())!=XmlPullParser.END_DOCUMENT)if(ev==XmlPullParser.START_TAG){
    if("item".equals(p.getName())){
     String id=attr(p,"id"),href=attr(p,"href"),mt=attr(p,"media-type");
     if(id!=null&&href!=null&&(mt==null||mt.contains("xhtml")||mt.contains("html")))manifest.put(id,resolve(opfPath,href));
    }
    if("itemref".equals(p.getName())){String id=attr(p,"idref");if(id!=null)spine.add(id);}
   }
   StringBuilder out=new StringBuilder();
   for(String id:spine){
    String n=manifest.get(id);
    if(n!=null)try{out.append(toText(entry(z,n))).append("\n\n");}catch(Exception ignored){}
    if(out.length()>600000)break;
   }
   return out.toString();
  }finally{z.close();}
 }
 private String entry(ZipFile z,String name)throws Exception{
  ZipEntry e=z.getEntry(name);if(e==null)throw new Exception("Conteúdo ausente");
  InputStream in=z.getInputStream(e);ByteArrayOutputStream out=new ByteArrayOutputStream();
  byte[] b=new byte[4096];int n;while((n=in.read(b))!=-1)out.write(b,0,n);
  in.close();return new String(out.toByteArray(),"UTF-8");
 }
 private XmlPullParser parser(String s)throws Exception{
  XmlPullParserFactory f=XmlPullParserFactory.newInstance();XmlPullParser p=f.newPullParser();p.setInput(new StringReader(s));return p;
 }
 private String attr(XmlPullParser p,String n){
  String v=p.getAttributeValue(null,n);
  if(v==null)for(int i=0;i<p.getAttributeCount();i++)if(n.equals(p.getAttributeName(i)))return p.getAttributeValue(i);
  return v;
 }
 private String toText(String x)throws Exception{
  XmlPullParser p=parser(x);StringBuilder b=new StringBuilder();int ev,skip=0;
  while((ev=p.next())!=XmlPullParser.END_DOCUMENT){
   if(ev==XmlPullParser.START_TAG){
    String t=p.getName().toLowerCase();
    if(t.equals("script")||t.equals("style"))skip++;
    if(skip==0&&(t.equals("p")||t.equals("div")||t.matches("h[1-6]")||t.equals("li")||t.equals("br")))b.append("\n\n");
   }else if(ev==XmlPullParser.END_TAG){
    String t=p.getName().toLowerCase();
    if((t.equals("script")||t.equals("style"))&&skip>0)skip--;
    if(skip==0&&(t.equals("p")||t.equals("div")||t.matches("h[1-6]")||t.equals("li")))b.append("\n\n");
   }else if(ev==XmlPullParser.TEXT&&skip==0)b.append(p.getText());
  }
  return b.toString().replaceAll("[ \\t]+"," ").replaceAll(" *\\n *","\n").trim();
 }
 private String resolve(String opf,String href){
  String base=opf.contains("/")?opf.substring(0,opf.lastIndexOf('/')+1):"";
  String[] a=(base+href).split("/");ArrayList<String> r=new ArrayList<String>();
  for(String s:a){if(s.equals("..")){if(!r.isEmpty())r.remove(r.size()-1);}else if(s.length()>0&&!s.equals("."))r.add(s);}
  StringBuilder b=new StringBuilder();for(String s:r){if(b.length()>0)b.append('/');b.append(s);}return b.toString();
 }
}