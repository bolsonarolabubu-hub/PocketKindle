package com.pocketkindle;
import android.app.Activity;
import android.os.Bundle;
import android.content.SharedPreferences;
import android.view.View;
import android.widget.*;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserFactory;
import java.io.*;
import java.util.*;
import java.util.zip.*;

public class EpubReader extends Activity {
 private static final int PAGE_CHARS=520;
 private String path, text=""; private int page=0,count=1;
 private TextView body,label; private Button back,next;
 @Override public void onCreate(Bundle b){
  super.onCreate(b); path=getIntent().getStringExtra("path"); String title=getIntent().getStringExtra("title");
  LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setPadding(8,8,8,8);
  TextView head=new TextView(this);head.setText(title==null?"Livro":title);head.setTextSize(18);root.addView(head);
  ScrollView scroll=new ScrollView(this);body=new TextView(this);body.setTextSize(19);body.setTextColor(0xff222222);body.setLineSpacing(3,1f);body.setPadding(5,12,5,12);scroll.addView(body);
  root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
  LinearLayout bar=new LinearLayout(this);back=new Button(this);back.setText("Anterior");next=new Button(this);next.setText("Próxima");label=new TextView(this);label.setGravity(17);
  bar.addView(back,new LinearLayout.LayoutParams(0,-2,1));bar.addView(label,new LinearLayout.LayoutParams(0,-2,1));bar.addView(next,new LinearLayout.LayoutParams(0,-2,1));root.addView(bar);setContentView(root);
  back.setOnClickListener(new View.OnClickListener(){public void onClick(View v){if(page>0){page--;showPage();}}});
  next.setOnClickListener(new View.OnClickListener(){public void onClick(View v){if(page+1<count){page++;showPage();}}});
  try{ text=loadEpub(path); if(text.length()==0)throw new Exception("Não encontrei texto neste EPUB.");
   count=Math.max(1,(text.length()+PAGE_CHARS-1)/PAGE_CHARS);
   page=getSharedPreferences("reading",0).getInt("p"+path.hashCode(),0);if(page>=count)page=0;showPage();
  }catch(Exception e){Toast.makeText(this,"Erro ao abrir EPUB: "+e.getMessage(),Toast.LENGTH_LONG).show();finish();}
 }
 private void showPage(){
  int s=page*PAGE_CHARS,e=Math.min(text.length(),s+PAGE_CHARS);
  if(e<text.length()){int k=text.lastIndexOf(' ',e);if(k>s+80)e=k;}
  body.setText(text.substring(s,e).trim());label.setText((page+1)+" / "+count);back.setEnabled(page>0);next.setEnabled(page+1<count);
  getSharedPreferences("reading",0).edit().putInt("p"+path.hashCode(),page).commit();
 }
 private String loadEpub(String file)throws Exception{
  ZipFile z=new ZipFile(file);
  try{
   String c=entry(z,"META-INF/container.xml"),opfPath=null;XmlPullParser p=parser(c);int ev;
   while((ev=p.next())!=XmlPullParser.END_DOCUMENT)if(ev==XmlPullParser.START_TAG&&"rootfile".equals(p.getName())){opfPath=attr(p,"full-path");break;}
   if(opfPath==null)throw new Exception("Arquivo EPUB inválido");
   p=parser(entry(z,opfPath));HashMap<String,String> manifest=new HashMap<String,String>();ArrayList<String> spine=new ArrayList<String>();
   while((ev=p.next())!=XmlPullParser.END_DOCUMENT)if(ev==XmlPullParser.START_TAG){
    if("item".equals(p.getName())){String id=attr(p,"id"),href=attr(p,"href"),mt=attr(p,"media-type");if(id!=null&&href!=null&&(mt==null||mt.contains("xhtml")||mt.contains("html")))manifest.put(id,resolve(opfPath,href));}
    if("itemref".equals(p.getName())){String id=attr(p,"idref");if(id!=null)spine.add(id);}
   }
   StringBuilder out=new StringBuilder();
   for(String id:spine){String n=manifest.get(id);if(n!=null)try{out.append(toText(entry(z,n))).append("\n\n");}catch(Exception ignored){} if(out.length()>600000)break;}
   return out.toString();
  }finally{z.close();}
 }
 private String entry(ZipFile z,String name)throws Exception{
  ZipEntry e=z.getEntry(name);if(e==null)throw new Exception("Conteúdo ausente");InputStream in=z.getInputStream(e);ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] b=new byte[4096];int n;
  while((n=in.read(b))!=-1)out.write(b,0,n);in.close();return new String(out.toByteArray(),"UTF-8");
 }
 private XmlPullParser parser(String s)throws Exception{XmlPullParserFactory f=XmlPullParserFactory.newInstance();XmlPullParser p=f.newPullParser();p.setInput(new StringReader(s));return p;}
 private String attr(XmlPullParser p,String n){String v=p.getAttributeValue(null,n);if(v==null)for(int i=0;i<p.getAttributeCount();i++)if(n.equals(p.getAttributeName(i)))return p.getAttributeValue(i);return v;}
 private String toText(String x)throws Exception{
  XmlPullParser p=parser(x);StringBuilder b=new StringBuilder();int ev,skip=0;
  while((ev=p.next())!=XmlPullParser.END_DOCUMENT){
   if(ev==XmlPullParser.START_TAG){String t=p.getName().toLowerCase();if(t.equals("script")||t.equals("style"))skip++;if(skip==0&&(t.equals("p")||t.equals("div")||t.matches("h[1-6]")||t.equals("li")||t.equals("br")))b.append("\n\n");}
   else if(ev==XmlPullParser.END_TAG){String t=p.getName().toLowerCase();if((t.equals("script")||t.equals("style"))&&skip>0)skip--;if(skip==0&&(t.equals("p")||t.equals("div")||t.matches("h[1-6]")||t.equals("li")))b.append("\n\n");}
   else if(ev==XmlPullParser.TEXT&&skip==0)b.append(p.getText());
  }
  return b.toString().replaceAll("[ \\t]+"," ").replaceAll(" *\\n *","\n").trim();
 }
 private String resolve(String opf,String href){
  String base=opf.contains("/")?opf.substring(0,opf.lastIndexOf('/')+1):"";String[] a=(base+href).split("/");ArrayList<String> r=new ArrayList<String>();
  for(String s:a){if(s.equals("..")){if(!r.isEmpty())r.remove(r.size()-1);}else if(s.length()>0&&!s.equals("."))r.add(s);}
  StringBuilder b=new StringBuilder();for(String s:r){if(b.length()>0)b.append('/');b.append(s);}return b.toString();
 }
}